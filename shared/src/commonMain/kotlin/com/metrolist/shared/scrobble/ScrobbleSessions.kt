package com.metrolist.shared.scrobble

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.metrolist.shared.settings.Settings
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

data class ScrobbleAccount(
    val provider: ScrobbleProvider,
    val account: String,
    val credential: String,
)

object ScrobbleSessions {
    private val mutex = Mutex()

    private var listenBrainzAccount: ScrobbleAccount? by mutableStateOf(loadListenBrainzAccount())

    fun current(provider: ScrobbleProvider): ScrobbleAccount? =
        when (provider) {
            ScrobbleProvider.LAST_FM -> null
            ScrobbleProvider.LISTEN_BRAINZ -> listenBrainzAccount
        }

    fun restorePersistedAccounts() {
        listenBrainzAccount = loadListenBrainzAccount()
    }

    suspend fun enqueueIfCurrent(
        account: ScrobbleAccount,
        scrobble: PendingScrobble,
    ) = mutex.withLock {
        if (current(account.provider) == account) PendingScrobbleStore.upsert(scrobble)
    }

    suspend fun enqueueIfCurrent(scrobbles: List<Pair<ScrobbleAccount, PendingScrobble>>) =
        mutex.withLock {
            PendingScrobbleStore.upsert(scrobbles.filter { (account, _) -> current(account.provider) == account }.map { it.second })
        }

    suspend fun connectListenBrainz(
        account: String,
        credential: String,
    ) = mutex.withLock {
        require(account.isNotBlank() && credential.isNotBlank())
        PendingScrobbleStore.clear(ScrobbleProvider.LISTEN_BRAINZ)
        Settings.shared.listenBrainzUsername = account
        Settings.shared.listenBrainzToken = credential
        Settings.shared.listenBrainzEnabled = true
        listenBrainzAccount = ScrobbleAccount(ScrobbleProvider.LISTEN_BRAINZ, account, credential)
    }

    suspend fun disconnect(
        provider: ScrobbleProvider,
        expectedCredential: String? = null,
    ): Boolean =
        mutex.withLock {
            val current = current(provider)
            if (expectedCredential != null && current?.credential != expectedCredential) return@withLock false
            when (provider) {
                ScrobbleProvider.LAST_FM -> return@withLock false

                ScrobbleProvider.LISTEN_BRAINZ -> {
                    listenBrainzAccount = null
                    Settings.shared.listenBrainzToken = ""
                    Settings.shared.listenBrainzUsername = ""
                }
            }
            PendingScrobbleStore.clear(provider)
            true
        }

    private fun loadListenBrainzAccount(): ScrobbleAccount? {
        val credential = Settings.shared.listenBrainzToken
        val account = Settings.shared.listenBrainzUsername
        return if (credential.isBlank() || account.isBlank()) {
            null
        } else {
            ScrobbleAccount(ScrobbleProvider.LISTEN_BRAINZ, account, credential)
        }
    }
}
