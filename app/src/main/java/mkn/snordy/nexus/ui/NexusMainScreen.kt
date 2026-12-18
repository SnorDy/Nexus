package mkn.snordy.nexus.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Note
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import mkn.snordy.nexus.viewModel.NexusViewModel
import androidx.core.net.toUri
import mkn.snordy.nexus.viewModel.AuthState
import mkn.snordy.nexus.viewModel.AuthViewModel
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.TopAppBarDefaults
import mkn.snordy.nexus.ui.components.NexusButton
import mkn.snordy.nexus.ui.components.NexusCard
import mkn.snordy.nexus.ui.theme.NexusBackground
import mkn.snordy.nexus.ui.theme.NexusGradients
import mkn.snordy.nexus.ui.theme.NexusSurface

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NexusMainScreen(
    onNavigateToAuth: () -> Unit,
    onNavigateToNote: () -> Unit,
    onNavigateToFunctions: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: NexusViewModel = viewModel(),
    authViewModel: AuthViewModel
) {
    val context = LocalContext.current
    val authState by authViewModel.authState.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var overlaySettingsOpened by rememberSaveable {
        mutableStateOf(false)
    }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val micGranted = permissions[Manifest.permission.RECORD_AUDIO] == true ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.RECORD_AUDIO
                ) == PackageManager.PERMISSION_GRANTED

        if (micGranted) {
            viewModel.startService(context)
        }
    }

    val callPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val contactsGranted =
            permissions[Manifest.permission.READ_CONTACTS] == true ||
                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.READ_CONTACTS
                    ) == PackageManager.PERMISSION_GRANTED

        val callGranted =
            permissions[Manifest.permission.CALL_PHONE] == true ||
                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.CALL_PHONE
                    ) == PackageManager.PERMISSION_GRANTED

        viewModel.setCallPermissionResult(contactsGranted && callGranted)
        if (!Settings.canDrawOverlays(context) && !overlaySettingsOpened) {
            overlaySettingsOpened = true

            context.startActivity(
                Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    "package:${context.packageName}".toUri()
                )
            )
        }
    }
    LaunchedEffect(Unit) {
        val permissions = arrayOf(
            Manifest.permission.READ_CONTACTS,
            Manifest.permission.CALL_PHONE,
            Manifest.permission.POST_NOTIFICATIONS
        )

        val allGranted = permissions.all {
            ContextCompat.checkSelfPermission(
                context,
                it
            ) == PackageManager.PERMISSION_GRANTED
        }

        if (!allGranted) {
            callPermissionLauncher.launch(permissions)
        } else if (!Settings.canDrawOverlays(context) && !overlaySettingsOpened) {
            overlaySettingsOpened = true

            context.startActivity(
                Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    "package:${context.packageName}".toUri()
                )
            )
        }
    }

    val checkPermissionsAndStart = {
        val permissionsToRequest = mutableListOf(Manifest.permission.RECORD_AUDIO)

        val allGranted = permissionsToRequest.all {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }

        if (allGranted) {
            viewModel.startService(context)
        } else {
            permissionLauncher.launch(permissionsToRequest.toTypedArray())
        }
    }

    val drawerItemColors = NavigationDrawerItemDefaults.colors(
        unselectedContainerColor = Color.Transparent,
        selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),

        unselectedIconColor = MaterialTheme.colorScheme.primary,
        selectedIconColor = MaterialTheme.colorScheme.primary,

        unselectedTextColor = MaterialTheme.colorScheme.onSurface,
        selectedTextColor = MaterialTheme.colorScheme.primary
    )
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier.width(280.dp),
                drawerContainerColor = NexusSurface,
                drawerContentColor = MaterialTheme.colorScheme.onSurface
            ) {

                Text(
                    text = "NEXUS",
                    modifier = Modifier.padding(
                        start = 20.dp,
                        top = 0.dp,
                        bottom = 20.dp
                    ),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )


                when (val state = authState) {

                    is AuthState.Success -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    horizontal = 16.dp,
                                    vertical = 12.dp
                                ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .padding(end = 12.dp)
                                    .size(24.dp)
                            )

                            Text(
                                text = state.userName,
                                color = MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                        )

                        NavigationDrawerItem(
                            colors = drawerItemColors,
                            label = { Text("Выйти из аккаунта") },
                            icon = {
                                Icon(Icons.Default.Logout, contentDescription = null)
                            },
                            selected = false,
                            onClick = {
                                scope.launch {
                                    drawerState.close()
                                    authViewModel.signOut()
                                }
                            },
                            modifier = Modifier.padding(
                                NavigationDrawerItemDefaults.ItemPadding
                            )
                        )
                    }

                    AuthState.Idle -> {
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                        )
                        NavigationDrawerItem(
                            colors = drawerItemColors,
                            label = { Text("Войти в аккаунт") },
                            icon = {
                                Icon(Icons.Default.Login, contentDescription = null)
                            },
                            selected = false,
                            onClick = {
                                scope.launch { drawerState.close() }
                                onNavigateToAuth()
                            },
                            modifier = Modifier.padding(
                                NavigationDrawerItemDefaults.ItemPadding
                            )
                        )
                    }

                    AuthState.CheckingSession,
                    AuthState.Loading,
                    is AuthState.EmailConfirmation,
                    is AuthState.Error -> {

                    }
                }

                NavigationDrawerItem(
                    colors = drawerItemColors,
                    label = { Text("Заметки") },
                    icon = { Icon(Icons.Default.Note, contentDescription = null) },
                    selected = false,
                    onClick = {
                        onNavigateToNote()
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
                NavigationDrawerItem(
                    colors = drawerItemColors,
                    label = { Text("Возможности Nexus") },
                    icon = {
                        Icon(
                            Icons.Default.Info,
                            contentDescription = null
                        )
                    },
                    selected = false,
                    onClick = {
                        scope.launch {
                            drawerState.close()
                            onNavigateToFunctions()
                        }
                    },
                    modifier = Modifier.padding(
                        NavigationDrawerItemDefaults.ItemPadding
                    )
                )

            }
        }
    ) {
        Scaffold(
            containerColor = NexusBackground,
            topBar = {
                TopAppBar(
                    windowInsets = WindowInsets(0, 0, 0, 0),
                    title = {
                        Text(
                            text = "Nexus",
                            style = MaterialTheme.typography.titleLarge
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = {
                                scope.launch { drawerState.open() }
                            }
                        ) {
                            Icon(
                                Icons.Default.Menu,
                                contentDescription = "Меню",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        titleContentColor = MaterialTheme.colorScheme.onBackground
                    )
                )
            }
        ) { innerPadding ->

            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                NexusCard(
                    modifier = Modifier.padding(horizontal = 24.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "NEXUS",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.primary
                        )

                        when {
                            uiState.isStopped -> {
                                Text(
                                    text = "Nexus готов к запуску",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                NexusButton(
                                    text = "Запустить",
                                    onClick = checkPermissionsAndStart
                                )
                            }

                            uiState.isLoading -> {
                                CircularProgressIndicator(
                                    color = MaterialTheme.colorScheme.primary
                                )

                                Text(
                                    text = "Загрузка нейросетей...",
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            uiState.error != null -> {
                                Text(
                                    text = "Ошибка: ${uiState.error}",
                                    color = MaterialTheme.colorScheme.error
                                )

                                NexusButton(
                                    text = "Перезапустить",
                                    onClick = {
                                        viewModel.stopService(context)
                                    }
                                )
                            }

                            uiState.isListening -> {
                                Text(
                                    text = if (uiState.isExecuting) {
                                        "Nexus выполняет команду..."
                                    } else {
                                        "Nexus слушает..."
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )

                                NexusButton(
                                    text = "Остановить",
                                    onClick = {
                                        viewModel.stopService(context)
                                    }
                                )
                            }
                        }
                    }
                }
            }

        }
    }
}