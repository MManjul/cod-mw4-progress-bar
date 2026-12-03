package com.cr7.progressbar

import com.cr7.progressbar.ui.Cr7ProgressBarUi
import com.intellij.ide.ui.LafManager
import com.intellij.ide.ui.LafManagerListener
import com.intellij.openapi.project.Project
import com.intellij.openapi.startup.ProjectActivity
import javax.swing.UIManager

class Cr7ProgressBarLafListener : LafManagerListener {
    override fun lookAndFeelChanged(source: LafManager) {
        registerProgressBarUi()
    }

    companion object {
        fun registerProgressBarUi() {
            val uiClassName = Cr7ProgressBarUi::class.java.name
            UIManager.put("ProgressBarUI", uiClassName)
            UIManager.getDefaults()[uiClassName] = Cr7ProgressBarUi::class.java
        }
    }
}

class Cr7ProgressBarStartupActivity : ProjectActivity {
    override suspend fun execute(project: Project) {
        Cr7ProgressBarLafListener.registerProgressBarUi()
    }
}
