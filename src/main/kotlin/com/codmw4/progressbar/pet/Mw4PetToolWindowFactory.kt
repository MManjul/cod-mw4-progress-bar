package com.codmw4.progressbar.pet

import com.intellij.openapi.project.DumbAware
import com.intellij.openapi.project.Project
import com.intellij.openapi.util.Disposer
import com.intellij.openapi.wm.ToolWindow
import com.intellij.openapi.wm.ToolWindowFactory
import com.intellij.ui.content.ContentFactory

class Mw4PetToolWindowFactory : ToolWindowFactory, DumbAware {
    override fun createToolWindowContent(project: Project, toolWindow: ToolWindow) {
        val petPanel = Mw4PetPanel()
        val content = ContentFactory.getInstance().createContent(petPanel, "", false)
        Disposer.register(content, petPanel)
        toolWindow.contentManager.addContent(content)
    }
}
