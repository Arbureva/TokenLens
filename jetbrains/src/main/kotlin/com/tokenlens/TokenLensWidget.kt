package com.tokenlens

import com.intellij.openapi.Disposable
import com.intellij.openapi.editor.EditorFactory
import com.intellij.openapi.editor.event.CaretEvent
import com.intellij.openapi.editor.event.CaretListener
import com.intellij.openapi.editor.event.SelectionEvent
import com.intellij.openapi.editor.event.SelectionListener
import com.intellij.openapi.project.Project
import com.intellij.openapi.util.Disposer
import com.intellij.openapi.wm.StatusBar
import com.intellij.openapi.wm.StatusBarWidget
import com.intellij.openapi.wm.StatusBarWidgetFactory
import com.intellij.util.Alarm
import com.intellij.util.Consumer
import com.knuddels.jtokkit.Encodings
import com.knuddels.jtokkit.api.Encoding
import com.knuddels.jtokkit.api.EncodingType
import java.awt.event.MouseEvent

/** 注册状态栏 Widget 的工厂 */
class TokenLensWidgetFactory : StatusBarWidgetFactory {
    override fun getId() = "TokenLensWidget"
    override fun getDisplayName() = "TokenLens"
    override fun isAvailable(project: Project) = true
    override fun createWidget(project: Project): StatusBarWidget = TokenLensWidget(project)
    override fun disposeWidget(widget: StatusBarWidget) = Disposer.dispose(widget)
    override fun canBeEnabledOn(statusBar: StatusBar) = true
}

class TokenLensWidget(private val project: Project) :
    StatusBarWidget, StatusBarWidget.TextPresentation {

    private var statusBar: StatusBar? = null
    private var text: String = ""
    private val alarm = Alarm(Alarm.ThreadToUse.SWING_THREAD, this)

    private val registry = Encodings.newDefaultEncodingRegistry()
    private var encodingType = EncodingType.O200K_BASE
    private val encoding: Encoding get() = registry.getEncoding(encodingType)

    override fun ID() = "TokenLensWidget"
    override fun getPresentation(): StatusBarWidget.WidgetPresentation = this
    override fun getText() = text
    override fun getAlignment() = 0f
    override fun getTooltipText() =
        "TokenLens:选区 token 数(词表 ${encodingType.name.lowercase()})。点击切换 o200k ↔ cl100k"

    /** 点击状态栏项切换词表 */
    override fun getClickConsumer() = Consumer<MouseEvent> {
        encodingType = if (encodingType == EncodingType.O200K_BASE)
            EncodingType.CL100K_BASE else EncodingType.O200K_BASE
        scheduleUpdate()
    }

    override fun install(statusBar: StatusBar) {
        this.statusBar = statusBar
        val multicaster = EditorFactory.getInstance().eventMulticaster
        val parent: Disposable = this
        multicaster.addSelectionListener(object : SelectionListener {
            override fun selectionChanged(e: SelectionEvent) = scheduleUpdate()
        }, parent)
        multicaster.addCaretListener(object : CaretListener {
            override fun caretPositionChanged(e: CaretEvent) = scheduleUpdate()
        }, parent)
    }

    /** 150ms 防抖,避免拖选时频繁跑 BPE */
    private fun scheduleUpdate() {
        alarm.cancelAllRequests()
        alarm.addRequest({ updateText() }, 150)
    }

    private fun updateText() {
        val editor = com.intellij.openapi.fileEditor.FileEditorManager
            .getInstance(project).selectedTextEditor
        val selected = editor?.caretModel?.allCarets
            ?.mapNotNull { it.selectedText }
            ?.filter { it.isNotEmpty() }
            ?.joinToString("\n")

        text = if (selected.isNullOrEmpty()) {
            ""
        } else if (selected.length > 2_000_000) {
            "Tokens: 选区过长"
        } else {
            val n = encoding.countTokens(selected)
            val tag = if (encodingType == EncodingType.O200K_BASE) "o200k" else "cl100k"
            "Tokens: %,d (%s)".format(n, tag)
        }
        statusBar?.updateWidget(ID())
    }

    override fun dispose() {
        alarm.cancelAllRequests()
        statusBar = null
    }
}
