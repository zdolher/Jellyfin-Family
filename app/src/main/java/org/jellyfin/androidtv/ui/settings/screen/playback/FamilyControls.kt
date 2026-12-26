package org.jellyfin.androidtv.ui.settings.screen.playback

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import org.jellyfin.androidtv.R
import org.jellyfin.androidtv.auth.repository.Session
import org.jellyfin.androidtv.auth.repository.SessionRepository
import org.jellyfin.androidtv.auth.repository.SessionRepositoryState
import org.jellyfin.androidtv.ui.base.Text
import org.jellyfin.androidtv.ui.base.form.Checkbox
import org.jellyfin.androidtv.ui.base.list.ListButton
import org.jellyfin.androidtv.ui.base.list.ListSection
import org.jellyfin.androidtv.ui.navigation.focus.focusKey
import org.jellyfin.androidtv.ui.settings.composable.SettingsColumn
import org.jellyfin.sdk.api.client.ApiClient
import org.jellyfin.sdk.api.client.extensions.userApi
import org.jellyfin.sdk.model.api.UserDto
import org.koin.compose.koinInject

internal suspend fun isFamilyAdmin(api: ApiClient, session: Session): Boolean = try {
	val user = api.userApi.getCurrentUser().content
	user.id == session.userId && user.policy?.isAdministrator == true
} catch (cancelled: CancellationException) {
	throw cancelled
} catch (_: Exception) {
	false
}

@Composable
internal fun FamilyControls(session: Session, exit: () -> Unit) {
	val repository = koinInject<SessionRepository>()
	val api = koinInject<ApiClient>()
	val locks = LocalContext.current.getSharedPreferences("seek_lock", Context.MODE_PRIVATE)
	val scope = rememberCoroutineScope()
	var profiles by remember { mutableStateOf<List<UserDto>>(emptyList()) }
	var target by remember { mutableStateOf<UserDto?>(null) }
	var loading by remember { mutableStateOf(true) }
	var saving by remember { mutableStateOf(false) }
	var failed by remember { mutableStateOf(false) }
	var locked by remember { mutableStateOf(false) }
	fun current() = repository.state.value == SessionRepositoryState.READY && repository.currentSession.value == session
	fun lockKey(user: UserDto) = "${session.serverId}/${user.id}"
	fun back() {
		if (target == null || failed) exit() else target = null
	}
	BackHandler { back() }
	LaunchedEffect(session) {
		try {
			check(current() && isFamilyAdmin(api, session))
			val users = api.userApi.getUsers().content
			check(current())
			profiles = users.sortedBy { it.name.orEmpty().lowercase() }
		} catch (cancelled: CancellationException) {
			throw cancelled
		} catch (_: Exception) {
			failed = true
		} finally {
			loading = false
		}
	}
	val selected = target
	SettingsColumn {
		item {
			ListSection(headingContent = { Text(stringResource(R.string.family_controls)) })
		}
		when {
			failed || loading -> item {
				ListSection(headingContent = { Text(stringResource(if (failed) R.string.family_error else R.string.family_loading)) })
			}
			selected == null -> {
				for (profile in profiles) {
					item(key = profile.id.toString()) {
						ListButton(
							headingContent = { Text(profile.name ?: profile.id.toString()) },
							onClick = {
								locked = locks.getBoolean(lockKey(profile), false)
								target = profile
							},
							modifier = Modifier.focusKey("family_${profile.id}"),
						)
					}
				}
			}
			else -> {
				item { ListSection(headingContent = { Text(selected.name ?: selected.id.toString()) }) }
				item {
					ListButton(
						headingContent = { Text(stringResource(R.string.pref_lock_seeking)) },
						trailingContent = { Checkbox(checked = locked) },
						onClick = {
							if (!saving) {
								saving = true
								scope.launch {
									try {
										if (!current() || !isFamilyAdmin(api, session) || !current()) {
											failed = true
										} else if (target == selected) {
											locked = !locked
											locks.edit().putBoolean(lockKey(selected), locked).apply()
										}
									} finally {
										saving = false
									}
								}
							}
						},
						modifier = Modifier.focusKey("family_lock"),
					)
				}
			}
		}
		item {
			ListButton(
				headingContent = { Text(stringResource(R.string.family_back)) },
				onClick = { back() },
				modifier = Modifier.focusKey("family_back"),
			)
		}
	}
}
