package com.example.service

import android.accessibilityservice.AccessibilityService
import android.os.Bundle
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.example.data.model.UiNodeSummary
import com.example.engine.AccessibilityBridge

/**
 * Authorized Android Accessibility Control Engine.
 * Reads screen structure locally on-device for user-requested assistance and automation.
 * No screen content or screenshots are transmitted off-device by default.
 */
class UltronAccessibilityService : AccessibilityService() {

    private var lastCaptureTimeMs = 0L

    override fun onServiceConnected() {
        super.onServiceConnected()
        AccessibilityBridge.attachService(this)
        captureCurrentWindowSnapshot()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        val pkg = event.packageName?.toString().orEmpty()
        val eventName = when (event.eventType) {
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED -> "WINDOW_CHANGED"
            AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED -> "CONTENT_UPDATED"
            AccessibilityEvent.TYPE_VIEW_CLICKED -> "VIEW_CLICKED"
            AccessibilityEvent.TYPE_VIEW_FOCUSED -> "VIEW_FOCUSED"
            else -> "EVENT_${event.eventType}"
        }
        val appName = resolveAppLabel(pkg)

        AccessibilityBridge.updateSnapshot { current ->
            current.copy(
                isServiceConnected = true,
                activePackage = if (pkg.isNotBlank()) pkg else current.activePackage,
                activeAppName = if (appName.isNotBlank()) appName else current.activeAppName,
                lastEventType = eventName,
                lastEventTimestamp = System.currentTimeMillis()
            )
        }

        val now = System.currentTimeMillis()
        if (event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED || now - lastCaptureTimeMs > 600L) {
            lastCaptureTimeMs = now
            captureCurrentWindowSnapshot()
        }
    }

    override fun onInterrupt() {
        AccessibilityBridge.updateSnapshot { it.copy(currentTask = "Interrupted") }
    }

    override fun onDestroy() {
        AccessibilityBridge.detachService()
        super.onDestroy()
    }

    fun captureCurrentWindowSnapshot() {
        val root = rootInActiveWindow ?: return
        val collected = mutableListOf<UiNodeSummary>()
        var textCount = 0
        var clickCount = 0
        var editCount = 0

        fun walk(node: AccessibilityNodeInfo?, depth: Int) {
            if (node == null || depth > 14 || collected.size >= 40) return
            val text = node.text?.toString()?.trim().orEmpty()
            val desc = node.contentDescription?.toString()?.trim().orEmpty()
            val cls = node.className?.toString().orEmpty()
            val clickable = node.isClickable
            val editable = node.isEditable

            if (text.isNotBlank() || desc.isNotBlank()) textCount++
            if (clickable) clickCount++
            if (editable) editCount++

            if ((text.isNotBlank() || desc.isNotBlank() || editable) && node.isVisibleToUser) {
                collected.add(
                    UiNodeSummary(
                        id = node.viewIdResourceName ?: "node_${collected.size}",
                        text = text.take(80),
                        contentDescription = desc.take(80),
                        className = cls,
                        clickable = clickable,
                        editable = editable
                    )
                )
            }

            for (i in 0 until node.childCount) {
                val child = node.getChild(i)
                if (child != null) {
                    walk(child, depth + 1)
                }
            }
        }

        walk(root, 0)
        val pkg = root.packageName?.toString().orEmpty()
        AccessibilityBridge.updateSnapshot { current ->
            current.copy(
                isServiceConnected = true,
                activePackage = pkg.ifBlank { current.activePackage },
                activeAppName = resolveAppLabel(pkg).ifBlank { current.activeAppName },
                screenTextCount = textCount,
                clickableCount = clickCount,
                editableCount = editCount,
                visibleNodes = collected
            )
        }
    }

    fun executeGlobalBack(): Boolean = performGlobalAction(GLOBAL_ACTION_BACK)

    fun executeGlobalHome(): Boolean = performGlobalAction(GLOBAL_ACTION_HOME)

    fun executeScroll(forward: Boolean): Boolean {
        val root = rootInActiveWindow ?: return false
        val action = if (forward) {
            AccessibilityNodeInfo.ACTION_SCROLL_FORWARD
        } else {
            AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD
        }
        return findAndPerform(root) { node ->
            if (node.isScrollable) {
                node.performAction(action)
            } else false
        }
    }

    fun executeClickByText(query: String): Boolean {
        val root = rootInActiveWindow ?: return false
        val target = query.trim().lowercase()
        if (target.isEmpty()) return false

        val directMatches = root.findAccessibilityNodeInfosByText(query)
        directMatches?.forEach { candidate ->
            var current: AccessibilityNodeInfo? = candidate
            var hops = 0
            while (current != null && hops < 4) {
                if (current.isClickable) {
                    return current.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                }
                current = current.parent
                hops++
            }
        }

        return findAndPerform(root) { node ->
            val desc = node.contentDescription?.toString()?.lowercase().orEmpty()
            val text = node.text?.toString()?.lowercase().orEmpty()
            if (node.isClickable && (text.contains(target) || desc.contains(target))) {
                node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            } else false
        }
    }

    fun executeSetText(text: String): Boolean {
        val root = rootInActiveWindow ?: return false
        val focused = root.findFocus(AccessibilityNodeInfo.FOCUS_INPUT)
        val args = Bundle().apply {
            putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, text)
        }
        if (focused != null && focused.isEditable) {
            return focused.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)
        }
        return findAndPerform(root) { node ->
            if (node.isEditable && node.isVisibleToUser) {
                node.performAction(AccessibilityNodeInfo.ACTION_FOCUS)
                node.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)
            } else false
        }
    }

    private fun findAndPerform(
        node: AccessibilityNodeInfo?,
        predicate: (AccessibilityNodeInfo) -> Boolean
    ): Boolean {
        if (node == null) return false
        if (predicate(node)) return true
        for (i in 0 until node.childCount) {
            if (findAndPerform(node.getChild(i), predicate)) return true
        }
        return false
    }

    private fun resolveAppLabel(packageName: String): String {
        if (packageName.isBlank()) return ""
        return runCatching {
            val info = packageManager.getApplicationInfo(packageName, 0)
            packageManager.getApplicationLabel(info).toString()
        }.getOrElse { packageName.substringAfterLast('.') }
    }
}
