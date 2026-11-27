package com.fsck.k9.controller

import app.k9mail.legacy.message.controller.MessageReference
import com.fsck.k9.FakeLegacyAccount
import com.fsck.k9.K9RobolectricTest
import com.fsck.k9.backend.BackendManager
import net.thunderbird.components.core.logging.testing.TestLogger
import net.thunderbird.core.android.account.fake.FakeLegacyAccountManager
import net.thunderbird.core.featureflag.FeatureFlagResult
import net.thunderbird.feature.notification.testing.fake.FakeNotificationManager
import net.thunderbird.legacy.core.StubLocalDeleteOperationDecider
import net.thunderbird.legacy.core.mailstore.folder.FakeLocalMessageUidPrefixProvider
import net.thunderbird.legacy.core.mailstore.folder.FakeOutboxFolderManager
import org.junit.After
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.doAnswer
import org.mockito.kotlin.mock
import org.mockito.kotlin.spy
import org.mockito.kotlin.verify
import org.robolectric.RuntimeEnvironment

class MessagingControllerMoveMessageTest : K9RobolectricTest() {
    private val account = FakeLegacyAccount.create()
    private val accountManager = FakeLegacyAccountManager(listOf(account))
    private val testSubject = spy(
        MessagingController(
            RuntimeEnvironment.getApplication(),
            mock(),
            mock(),
            mock(),
            BackendManager(backendFactories = emptyMap(), accountManager = accountManager),
            mock(),
            mock(),
            StubLocalDeleteOperationDecider(),
            FakeLocalMessageUidPrefixProvider(),
            emptyList(),
            { FeatureFlagResult.Disabled },
            TestLogger(),
            TestLogger(),
            FakeNotificationManager(
                emitOnSend = { error("Unexpected notification") },
                emitOnDismissNotification = { error("Unexpected notification dismissal") },
                emitOnDismissId = { error("Unexpected notification dismissal") },
            ),
            FakeOutboxFolderManager(),
            accountManager,
        ),
    )

    @After
    fun tearDown() {
        testSubject.stop()
    }

    @Test
    fun `moveMessage should pass the mark as read flag`() {
        // Arrange
        val message = MessageReference(account.id, SOURCE_FOLDER_ID, MESSAGE_UID)
        doAnswer { }.`when`(testSubject).moveMessages(any(), any(), any(), any(), any())

        // Act
        testSubject.moveMessage(
            account.id,
            SOURCE_FOLDER_ID,
            message,
            SPAM_FOLDER_ID,
            markAsRead = true,
        )

        // Assert
        verify(testSubject).moveMessages(
            account.id,
            SOURCE_FOLDER_ID,
            listOf(message),
            SPAM_FOLDER_ID,
            true,
        )
    }

    private companion object {
        const val SOURCE_FOLDER_ID = 1L
        const val SPAM_FOLDER_ID = 2L
        const val MESSAGE_UID = "message-uid"
    }
}
