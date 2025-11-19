package necke.justin.android.pokedex

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import necke.justin.android.pokedex.ui.theme.PokédexTheme
import org.json.JSONArray

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        PokedexDataStore.init(this)
        setContent {
            PokédexTheme {
                PokedexLayout()
            }
        }
    }
}

@SuppressLint("LocalContextResourcesRead")
@Composable
 fun PokedexLayout(modifier: Modifier = Modifier) {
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

    LazyColumn (modifier) {
        items(mons) {mon ->
            PokemonRow(mon)
        }
    }
}

@Preview(showBackground = true, locale = "de")
@Composable
fun PokedexLayoutPreview() {
    PokedexDataStore.init(LocalContext.current)
    Column {
        if (BuildConfig.DEBUG) Text("Version 1.0. Debug Build. Do not distribute.\n©2025 Justin Necke. All rights reserved.")
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            PokedexLayout(
                modifier = Modifier
                    .padding(innerPadding)
            )
        }
    }
}

@SuppressLint("LocalContextResourcesRead", "DiscouragedApi")
@Composable
fun PokemonRowOld(number: Int = 1) {
    val context = LocalContext.current
    val numAsString: String = String.format("%03d", number)
    val caughtKey: Preferences.Key<Boolean> = booleanPreferencesKey("Caught${numAsString}")
    val dataStoreHelper = DataStoreHelper(context)
    val caughtFlow: Flow<Boolean> = dataStoreHelper.dataStore.data
        .map { preferences -> preferences[caughtKey] ?: false }

    val caught by caughtFlow.collectAsState(initial = false)
    val coroutineScope = rememberCoroutineScope()

    val spriteID = context.resources.getIdentifier("mon_sprite$number", "drawable", context.packageName)
    val stringID = context.resources.getIdentifier("poke_$numAsString", "string", context.packageName)
    val painterResource = painterResource(if(spriteID == 0) R.drawable.mon_sprite1 else spriteID)
    val pokeName = stringResource(if(stringID == 0) R.string.poke_1 else stringID)

    println(
        "Rendering pokemon row! \n" +
                "Number: $number\n" +
                "Number formatte as string: $numAsString\n" +
                "Is mon caught: $caught\n" +
                "Pokemon name: $pokeName"
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Checkbox(caught, {isChecked ->
            coroutineScope.launch {
                val helper = PokedexDataStore.get()
                helper.saveBoolean("ZA",1, "monStates", isChecked)
            }
        })

        Image(painterResource, contentDescription = null)
        Text(numAsString)
        Spacer(Modifier.width(20.dp))
        Text(pokeName)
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
        modifier = Modifier.fillMaxWidth()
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