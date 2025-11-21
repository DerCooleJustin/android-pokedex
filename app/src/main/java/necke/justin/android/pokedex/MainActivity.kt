package necke.justin.android.pokedex

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import necke.justin.android.pokedex.ui.theme.PokédexTheme
import org.json.JSONArray

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        PokedexDataStore.init(this)
        setContent {
            PokédexTheme {
                PokedexAppLayoutPreview()
            }
        }
    }
}

@SuppressLint("LocalContextResourcesRead")
@Composable
 fun PokedexAppLayout(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val pokedex: JSONArray = remember {
        JSONArray(
            context.resources
                .openRawResource(R.raw.pokedex_green)
                .bufferedReader().readText()
        )
    }
    val mons: List<Int> = List(pokedex.length()) {i ->
        pokedex.getInt(i)
    }

    Column(modifier) {
        if (BuildConfig.DEBUG) Text("Version 1.0. Debug Build. Do not distribute.\n©2025 Justin Necke. All rights reserved.")

        LazyVerticalGrid(
            columns = GridCells.Adaptive(140.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items (mons) { mon ->
                PokemonRow(mon)
            }
        }
    }
}

@Preview(showBackground = true, locale = "de")
@Composable
fun PokedexAppLayoutPreview() {
    PokedexDataStore.init(LocalContext.current)
    Column {
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            PokedexAppLayout(
                modifier = Modifier
                    .padding(innerPadding)
            )
        }
    }
}

@SuppressLint("DiscouragedApi")
@Composable
fun PokemonRow(monNationalNumber: Int = 230) {
    val resources = LocalResources.current
    val context = LocalContext.current

    val imageID = resources.getIdentifier("mon_sprite$monNationalNumber", "drawable", context.packageName)
    val painterResource = painterResource(if (imageID != 0) imageID else R.drawable.mon_sprite0)

    val stringID = resources.getIdentifier("poke_$monNationalNumber", "string", context.packageName)
    val pokeName = stringResource(if (stringID != 0) stringID else R.string.poke_000)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(end = 20.dp)
    ){
        Image(
            painterResource(R.drawable.mon_state),
            null,
            Modifier
                .height(with(LocalDensity.current) { 68.toDp() })
                .width(with(LocalDensity.current) { 56.toDp() })
        )
        Image(painterResource, null)
        Text(pokeName)
    }
}