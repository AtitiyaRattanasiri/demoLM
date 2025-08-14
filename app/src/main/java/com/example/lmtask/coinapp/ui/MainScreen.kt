package com.example.lmtask.coinapp.ui

import android.content.res.Configuration
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.example.lmtask.R
import com.example.lmtask.coinapp.model.Coin
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.runtime.livedata.observeAsState

@OptIn(ExperimentalMaterialApi::class, ExperimentalFoundationApi::class)
@Composable
fun MainScreen(
    viewModel: MainViewModel,
    onInvite: () -> Unit,
    openWebsite: (String) -> Unit,
    onSelectCoin: (String) -> Unit
) {
    val coins = viewModel.coins

    val loading by viewModel.loading.observeAsState(false)
    val selectedCoin by viewModel.selectedCoin.observeAsState()
    val error by viewModel.error.observeAsState()

    val uiState by viewModel.uiState
    val loadingMore by remember { viewModel.loadingMore }
    val autoRefreshError by remember { viewModel.autoRefreshError }
    val isAutoRefreshing by remember { viewModel.isAutoRefreshing }

    val scope = rememberCoroutineScope()

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    Column(modifier = Modifier.fillMaxSize()) {
        SearchBar(
            initial = viewModel.searchQuery,
            onQueryChanged = { q ->
                scope.launch {
                    delay(500)
                    viewModel.search(q)
                }
            },
            onClear = {
                viewModel.search("")
            }
        )

        if (viewModel.showTop3 && viewModel.top3.isNotEmpty()) {
            Top3Section(top3 = viewModel.top3)
        }

        SwipeRefresh(
            state = rememberSwipeRefreshState(isRefreshing = uiState is UiState.Loading || loading),
            onRefresh = { viewModel.refresh() },
            modifier = Modifier.fillMaxSize()
        ) {
            if (isLandscape) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(coins.size) { index ->
                        val coin = coins[index]
                        if (coin.isInvitePlaceholder) {
                            InviteItem(onInvite = onInvite)
                        } else {
                            CoinListItem(coin = coin, onClick = {
                                onSelectCoin(coin.uuid ?: "")
                                viewModel.selectCoin(coin.uuid ?: "")
                            })
                            if (index == coins.lastIndex - 3 && !loadingMore) {
                                LaunchedEffect(Unit) {
                                    viewModel.loadMore()
                                }
                            }
                        }
                    }

                    item {
                        if (loadingMore) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                        if (uiState is UiState.Error) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(text = (uiState as UiState.Error).message)
                                Button(onClick = { viewModel.refresh() }) {
                                    Text("Retry")
                                }
                            }
                        }
                        if (error != null) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(text = error ?: "Unknown error")
                                Button(onClick = { viewModel.refresh() }) {
                                    Text("Retry")
                                }
                            }
                        }
                        if (autoRefreshError != null) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(text = autoRefreshError ?: "Auto refresh error")
                                Button(onClick = { viewModel.startAutoRefresh() }) {
                                    Text("Retry")
                                }
                            }
                        }
                    }
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(coins.size) { index ->
                        val coin = coins[index]
                        if (coin.isInvitePlaceholder) {
                            InviteItem(onInvite = onInvite)
                        } else {
                            CoinListItem(coin = coin, onClick = {
                                onSelectCoin(coin.uuid ?: "")
                                viewModel.selectCoin(coin.uuid ?: "")
                            })
                            if (index == coins.lastIndex - 3 && !loadingMore) {
                                LaunchedEffect(Unit) {
                                    viewModel.loadMore()
                                }
                            }
                        }
                    }

                    item {
                        if (loadingMore) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                        if (uiState is UiState.Error) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(text = (uiState as UiState.Error).message)
                                Button(onClick = { viewModel.refresh() }) {
                                    Text("Retry")
                                }
                            }
                        }
                        if (error != null) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(text = error ?: "Unknown error")
                                Button(onClick = { viewModel.refresh() }) {
                                    Text("Retry")
                                }
                            }
                        }
                        if (autoRefreshError != null) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(text = autoRefreshError ?: "Auto refresh error")
                                Button(onClick = { viewModel.startAutoRefresh() }) {
                                    Text("Retry")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (selectedCoin != null) {
        ModalBottomSheetLayout(
            sheetContent = {
                if (loading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else {
                    CoinDetailSheet(
                        coin = selectedCoin!!,
                        openWebsite = { openWebsite(it) },
                        onClose = { viewModel.clearSelectedCoin() }
                    )
                }
            },
            sheetState = rememberModalBottomSheetState(initialValue = ModalBottomSheetValue.Expanded),
            content = {}
        )
    }
}


@Composable
fun SearchBar(initial: String = "", onQueryChanged: (String) -> Unit, onClear: () -> Unit) {
    var text by remember { mutableStateOf(initial) }
    OutlinedTextField(
        value = text,
        onValueChange = {
            text = it
            onQueryChanged(it)
        },
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        trailingIcon = {
            if (text.isNotEmpty()) {
                IconButton(onClick = { text = ""; onClear() }) {
                    Icon(Icons.Default.Clear, contentDescription = "Clear")
                }
            }
        },
        placeholder = { Text("Search") }
    )
}

@Composable
fun Top3Section(top3: List<Coin>) {
    Column(modifier = Modifier
        .fillMaxWidth()
        .padding(8.dp)) {
        Text("Top 3 rank crypto", style = MaterialTheme.typography.h6)
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            top3.forEach { coin ->
                Card(
                    modifier = Modifier.padding(4.dp),
                    elevation = 4.dp
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            painter = rememberAsyncImagePainter(coin.iconUrl),
                            contentDescription = coin.name,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(coin.symbol ?: "", style = MaterialTheme.typography.subtitle1)
                        Text(coin.name ?: "", style = MaterialTheme.typography.caption)
                        Spacer(modifier = Modifier.height(4.dp))
                        val price = coin.price ?: "-"
                        val priceChangePercent = "1.07"
                        Text(text = "$$price", style = MaterialTheme.typography.body2)
                        Text(
                            text = "↑ $priceChangePercent",
                            color = androidx.compose.ui.graphics.Color.Green,
                            style = MaterialTheme.typography.caption
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun InviteItem(onInvite: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable { onInvite() },
        backgroundColor = androidx.compose.ui.graphics.Color(0xFFD6EDFF)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_gift),
                    contentDescription = "Gift",
                    tint = androidx.compose.ui.graphics.Color.Unspecified,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "You can earn $10 when you invite a friend to buy crypto. ",
                    style = MaterialTheme.typography.body2
                )
                Text(
                    "Invite your friend",
                    style = MaterialTheme.typography.body2.copy(color = MaterialTheme.colors.primary),
                    modifier = Modifier.clickable { onInvite() }
                )
            }
        }
    }
}

@Composable
fun CoinListItem(coin: Coin, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.Start
        ) {
            Image(
                painter = rememberAsyncImagePainter(coin.iconUrl),
                contentDescription = coin.name,
                modifier = Modifier.size(40.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(text = coin.name ?: coin.symbol ?: "Unknown", style = MaterialTheme.typography.subtitle1)
                Text(text = coin.symbol ?: "", style = MaterialTheme.typography.caption)
            }
            Spacer(modifier = Modifier.weight(1f))
            Column {
                Text(text = coin.price ?: "-", style = MaterialTheme.typography.body1)
                Text(
                    text = if ((coin.rank ?: -1) > 0) "#${coin.rank}" else "-",
                    style = MaterialTheme.typography.caption
                )
            }
        }
    }
}

@Composable
fun CoinDetailSheet(coin: Coin, openWebsite: (String) -> Unit, onClose: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Text(text = "${coin.name} (${coin.symbol})", style = MaterialTheme.typography.h6)
            }
            Spacer(modifier = Modifier.weight(1f))
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "PRICE  $${coin.price ?: "N/A"}", style = MaterialTheme.typography.subtitle1)
        Text(text = "MARKET CAP  ${coin.marketCap ?: "N/A"}", style = MaterialTheme.typography.subtitle1)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = coin.description ?: "No description")
        Spacer(modifier = Modifier.height(12.dp))
        if (!coin.websiteUrl.isNullOrEmpty()) {
            Button(onClick = { openWebsite(coin.websiteUrl) }) {
                Text("GO TO WEBSITE")
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = onClose) {
            Text("Close")
        }
    }
}
