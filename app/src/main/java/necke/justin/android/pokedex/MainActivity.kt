package necke.justin.android.pokedex

import android.annotation.SuppressLint
import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.ImageLoader
import coil.compose.AsyncImagePainter
import coil.compose.rememberAsyncImagePainter
import necke.justin.android.pokedex.ui.theme.PokédexTheme
import org.json.JSONArray
import org.json.JSONObject

lateinit var typeData: JSONObject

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
fun PokedexAppLayout() {
    val context = LocalContext.current

    typeData = remember {
        JSONObject(context.assets.open("typeData.json")
            .bufferedReader().use { it.readText() }
        )
    }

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

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .systemBarsPadding()
            .fillMaxSize()
    ) {
        items (mons) { mon ->
            PokemonRow(mon)
        }
    }
}

//TODO: WHY DOES THE APP RELY ON THIS??????
@Composable
fun PokedexAppLayoutPreview() {
    PokedexDataStore.init(LocalContext.current)
    Surface(modifier = Modifier.fillMaxSize(), color = colorScheme.background) {
        PokedexAppLayout()
    }
}

@Composable
fun PokemonRow(monNationalNumber: Int) {
    val context: Context = LocalContext.current
    val locale = Locale.current.language

    //region Load mon Data

    //Load the JSON Object of this pokemon
    val pokeData = remember {
        JSONObject(
            context.assets.open("monData/$monNationalNumber.json")
                .bufferedReader().use { it.readText() }
        )
    }

    //Fetch the mons name in the users locale. If that fails, load in english. If that fails, abort with logcat error message
    val name: String = remember { getLocalMonName(pokeData, locale, monNationalNumber) }

    //Fetch the mons types, already localized
    val types: Array<String?> = remember { getLocalMonTypes(pokeData, locale, monNationalNumber) }

    //AsyncImagePainter, what do i have to say more?
    val monAsyncPainter: AsyncImagePainter = rememberAsyncImagePainter(
        model = "file:///android_asset/monImages/${monNationalNumber}.webp",
        imageLoader = ImageLoader.Builder(context).crossfade(50).build()
    )

    //endregion Load mon Data

    //region UI

    Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth())  {
        Row (Modifier
            .fillMaxWidth(0.8f)
            .height(64.dp)
            .background(colorScheme.surface, RoundedCornerShape(5.dp))
            .clickable(enabled = true, onClick = {
                Log.w("CLICK! CLICK! CLIIIIKKK!!!", "CLIVK HAPPENENEDDeEDD!!11!1! ON Mo N§$monNationalNumber")
            })
            .padding(start = 10.dp, end = 10.dp)
        ) {
            Image(monAsyncPainter, "Image of $name", Modifier.requiredSize(64.dp))

            Column(
                Modifier
                    /*.border(1.dp, Color.Red)*/
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                Text(name, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Row (
                    Modifier
                        .fillMaxWidth(0.5f)
                        /*.border(1.dp, Color.Green)*/,
                    horizontalArrangement = Arrangement.SpaceEvenly

                ) {
                    if (types[0] == null && types[1] == null) {
                        Text("???")
                    } else {
                        if (types[0] != null) Text(types[0]!!)
                        if (types[1] != null) Text(types[1]!!)
                    }
                }
            }
        }
    }

    //endregion
}

fun getLocalMonName(monData: JSONObject, locale: String, monNumber: Int = -1): String {

    if (!monData.has("names")) error("Invalid mon data for mon #$monNumber")

    val names: JSONObject = monData.getJSONObject("names")

    if (names.has(locale)) return names.getString(locale)
    if (names.has("en")) return names.getString("en")
    error("Neither regional nor english found for mon #$monNumber.")
}

fun getLocalMonTypes(monData: JSONObject, locale: String, monNumber: Int = -1): Array<String?> {
    val types: Array<String?> = arrayOfNulls(2)

    if (!monData.has("type1")) error("Invalid mon data for mon #$monNumber")
    val type1 = monData.getString("type1")

    val type2 = if (!monData.getString("type2").equals("null")) monData.getString("type2") else null

    if (!typeData.has(type1) || (type2 != null && !typeData.has(type2))) error("Invalid type data for types $type1 and/or $type2")

    types[0] =
        if (typeData.getJSONObject(type1).has(locale))
            typeData.getJSONObject(type1).getString(locale)
        else {
            if (typeData.getJSONObject(type1).has("en"))
                typeData.getJSONObject(type1).getString("en")
            else
                error("Neither regional nor english found for type $type1")
        }

    types[1] =
        if (type2 == null) null else {
            if (typeData.getJSONObject(type2).has(locale))
                typeData.getJSONObject(type2).getString(locale)
            else {
                if (typeData.getJSONObject(type2).has("en"))
                    typeData.getJSONObject(type2).getString("en")
                else
                    error("Neither regional nor english found for type $type1")
            }
        }

    return types
}