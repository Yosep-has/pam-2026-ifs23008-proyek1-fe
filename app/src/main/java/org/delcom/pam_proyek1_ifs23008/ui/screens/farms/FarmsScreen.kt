package org.delcom.pam_proyek1_ifs23008.ui.screens.farms

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import kotlinx.coroutines.flow.distinctUntilChanged
import org.delcom.pam_proyek1_ifs23008.R
import org.delcom.pam_proyek1_ifs23008.helper.ConstHelper
import org.delcom.pam_proyek1_ifs23008.helper.RouteHelper
import org.delcom.pam_proyek1_ifs23008.helper.ToolsHelper
import org.delcom.pam_proyek1_ifs23008.network.farm.data.ResponseFarmData
import org.delcom.pam_proyek1_ifs23008.ui.components.BottomNavComponent
import org.delcom.pam_proyek1_ifs23008.ui.components.LoadingUI
import org.delcom.pam_proyek1_ifs23008.ui.components.TopAppBarComponent
import org.delcom.pam_proyek1_ifs23008.ui.components.TopAppBarMenuItem
import org.delcom.pam_proyek1_ifs23008.ui.viewmodels.AuthLogoutUIState
import org.delcom.pam_proyek1_ifs23008.ui.viewmodels.AuthUIState
import org.delcom.pam_proyek1_ifs23008.ui.viewmodels.AuthViewModel
import org.delcom.pam_proyek1_ifs23008.ui.viewmodels.FarmViewModel
import org.delcom.pam_proyek1_ifs23008.ui.viewmodels.FarmsUIState

data class FilterOption(val label: String, val value: String)

val filterOptions = listOf(
    FilterOption("Semua", "all"),
    FilterOption("Sudah Vaksin", "done"),
    FilterOption("Belum Vaksin", "not_done")
)

@Composable
fun FarmsScreen(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    farmViewModel: FarmViewModel
) {
    val uiStateAuth by authViewModel.uiState.collectAsState()
    val uiStateFarm by farmViewModel.uiState.collectAsState()

    var isLoading by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf(TextFieldValue("")) }
    var farms by remember { mutableStateOf<List<ResponseFarmData>>(emptyList()) }
    var authToken by remember { mutableStateOf<String?>(null) }

    val listState = rememberLazyListState()

    // Deteksi scroll hampir ke bawah → load more
    val reachedBottom by remember {
        derivedStateOf {
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            val total = listState.layoutInfo.totalItemsCount
            total > 0 && lastVisible >= total - 2
        }
    }

    fun fetchFarms(filter: String? = null) {
        val token = (uiStateAuth.auth as? AuthUIState.Success)?.data?.authToken ?: return
        authToken = token
        isLoading = true
        farmViewModel.getAllFarms(token, searchQuery.text.ifBlank { null }, filter)
    }

    // Re-fetch setiap kali FarmsScreen aktif kembali
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    LaunchedEffect(currentBackStackEntry) {
        val route = currentBackStackEntry?.destination?.route ?: return@LaunchedEffect
        if (route != ConstHelper.RouteNames.Farms.path) return@LaunchedEffect
        if (uiStateAuth.auth !is AuthUIState.Success) {
            RouteHelper.to(navController, ConstHelper.RouteNames.Home.path, true)
            return@LaunchedEffect
        }
        fetchFarms()
    }

    // Update list saat data berubah
    LaunchedEffect(uiStateFarm.farms) {
        if (uiStateFarm.farms !is FarmsUIState.Loading) {
            isLoading = false
            farms = if (uiStateFarm.farms is FarmsUIState.Success)
                (uiStateFarm.farms as FarmsUIState.Success).data
            else emptyList()
        }
    }

    // Infinite scroll — load more saat scroll ke bawah
    LaunchedEffect(listState) {
        snapshotFlow { reachedBottom }
            .distinctUntilChanged()
            .collect { reached ->
                if (reached && uiStateFarm.hasMore) {
                    farmViewModel.loadMoreFarms()
                }
            }
    }

    fun onLogout(token: String) {
        isLoading = true
        authViewModel.logout(token)
    }

    LaunchedEffect(uiStateAuth.authLogout) {
        if (uiStateAuth.authLogout !is AuthLogoutUIState.Loading) {
            RouteHelper.to(navController, ConstHelper.RouteNames.AuthLogin.path, true)
        }
    }

    if (isLoading) { LoadingUI(); return }

    val menuItems = listOf(
        TopAppBarMenuItem("Profile", Icons.Filled.Person, ConstHelper.RouteNames.Profile.path),
        TopAppBarMenuItem("Logout", Icons.AutoMirrored.Filled.Logout, null,
            onClick = { onLogout(authToken ?: "") })
    )

    Column(
        modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background)
    ) {
        TopAppBarComponent(
            navController = navController,
            title = "Farms",
            showBackButton = false,
            customMenuItems = menuItems,
            withSearch = true,
            searchQuery = searchQuery,
            onSearchQueryChange = { searchQuery = it },
            onSearchAction = { fetchFarms() }
        )

        // Filter chips
        LazyRow(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filterOptions) { option ->
                FilterChip(
                    selected = uiStateFarm.activeFilter == option.value,
                    onClick = { fetchFarms(option.value) },
                    label = { Text(option.label, style = MaterialTheme.typography.labelMedium) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            FarmsUI(
                farms = farms,
                hasMore = uiStateFarm.hasMore,
                listState = listState,
                onOpen = { RouteHelper.to(navController, "farms/$it") }
            )
            FloatingActionButton(
                onClick = { RouteHelper.to(navController, ConstHelper.RouteNames.FarmsAdd.path) },
                modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) { Icon(Icons.Default.Add, contentDescription = "Tambah Farm") }
        }

        BottomNavComponent(navController = navController)
    }
}

@Composable
fun FarmsUI(
    farms: List<ResponseFarmData>,
    hasMore: Boolean,
    listState: androidx.compose.foundation.lazy.LazyListState,
    onOpen: (String) -> Unit
) {
    if (farms.isEmpty()) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            elevation = CardDefaults.cardElevation(4.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Text(
                text = "Tidak ada data!",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            )
        }
        return
    }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(farms, key = { it.id }) { farm ->
            FarmItemUI(farm = farm, onOpen = onOpen)
        }

        // Spinner saat masih ada data yang belum dimuat
        if (hasMore) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            "Memuat lebih banyak...",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FarmItemUI(farm: ResponseFarmData, onOpen: (String) -> Unit) {
    val context = LocalContext.current
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onOpen(farm.id) },
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(ToolsHelper.getFarmImage(farm.id, farm.updatedAt))
                    .diskCachePolicy(CachePolicy.DISABLED)
                    .memoryCachePolicy(CachePolicy.DISABLED)
                    .build(),
                contentDescription = farm.title,
                placeholder = painterResource(R.drawable.img_placeholder),
                error = painterResource(R.drawable.img_placeholder),
                modifier = Modifier.size(70.dp).clip(MaterialTheme.shapes.medium),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(farm.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(farm.description, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (!farm.lastVaccinationDate.isNullOrEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Vaksinasi: ${farm.lastVaccinationDate.take(10)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (farm.isDone) MaterialTheme.colorScheme.secondaryContainer
                            else MaterialTheme.colorScheme.tertiaryContainer
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (farm.isDone) "Sudah Vaksin" else "Belum Vaksin",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (farm.isDone) MaterialTheme.colorScheme.onSecondaryContainer
                        else MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }
        }
    }
}