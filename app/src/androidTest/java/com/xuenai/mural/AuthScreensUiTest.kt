package com.xuenai.mural

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AuthScreensUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun splashLoginAndMainWorkflowNavigationWorks() {
        // Wait for splash to advance to One-Tap Login
        composeRule.waitUntil(timeoutMillis = 5000L) {
            composeRule.onAllNodesWithText("本机号码一键登录")
                .fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithContentDescription("138 **** 2068").assertIsDisplayed()
        composeRule.onNodeWithText("中国移动提供认证服务").assertIsDisplayed()

        // Switch to SMS verification login
        composeRule.onNodeWithText("使用其他手机号").performClick()
        composeRule.onNodeWithText("验证码登录").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("请输入手机号").performTextInput("13912340421")
        composeRule.onNodeWithText("获取验证码").performClick()
        composeRule.onNodeWithText("60 秒后重试").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("请输入验证码").performTextInput("246810")
        composeRule.onNodeWithText("登录").performClick()
        composeRule.onNodeWithText("同意并继续").performClick()

        // Should enter Workbench (03 修复工作台)
        composeRule.waitUntil(timeoutMillis = 4000L) {
            composeRule.onAllNodesWithText("从一幅壁画开始")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("修复工作台").assertIsDisplayed()

        // Open 04 导入壁画 -> 05 标注缺损
        composeRule.onNodeWithText("试用这幅画").performClick()
        composeRule.onNodeWithText("导入壁画").assertIsDisplayed()
        composeRule.onNodeWithText("标注缺损").performClick()
        composeRule.onNodeWithText("开始初修").assertIsDisplayed()

        // Navigate back to Workbench & visit Color Picker / Archive / Profile tabs
        composeRule.onNodeWithContentDescription("返回").performClick()
        composeRule.onNodeWithContentDescription("返回").performClick()
        composeRule.onNodeWithText("拾色").performClick()
        composeRule.onNodeWithText("壁画采色").assertIsDisplayed()

        composeRule.onNodeWithText("画卷").performClick()
        composeRule.onNodeWithText("修复档案").assertIsDisplayed()

        composeRule.onNodeWithText("我的").performClick()
        composeRule.onNodeWithText("退出登录").assertIsDisplayed()
    }
}
