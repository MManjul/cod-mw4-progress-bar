package com.codmw4.progressbar

import com.codmw4.progressbar.ui.Mw4ProgressBarUi
import com.intellij.ide.ui.LafManager
import com.intellij.ide.ui.LafManagerListener
import com.intellij.openapi.project.Project
import com.intellij.openapi.startup.ProjectActivity
import javax.swing.UIManager

class Mw4ProgressBarLafListener : LafManagerListener {
    override fun lookAndFeelChanged(source: LafManager) {
        registerProgressBarUi()
    }

    companion object {
        fun registerProgressBarUi() {
            val uiClassName = Mw4ProgressBarUi::class.java.name
            UIManager.put("ProgressBarUI", uiClassName)
            UIManager.getDefaults()[uiClassName] = Mw4ProgressBarUi::class.java
        }
    }
}

class Mw4ProgressBarStartupActivity : ProjectActivity {
    override suspend fun execute(project: Project) {
        Mw4ProgressBarLafListener.registerProgressBarUi()
    }
}
