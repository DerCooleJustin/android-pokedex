package necke.justin.android.pokedex

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImagePainter
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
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
fun PokedexAppLayout(modifier: Modifier = Modifier) {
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

    Column(modifier) {
        if (BuildConfig.DEBUG) Text("                  Debug!!")

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items (mons) { mon ->
                PokemonRow(mon)
            }
        }
    }
}

//TODO: WHY DOES THE APP RELY ON THIS??????
@Composable
fun PokedexAppLayoutPreview() {
    PokedexDataStore.init(LocalContext.current)
    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        PokedexAppLayout(
            modifier = Modifier
                .padding(innerPadding)
        )
    }
}

@Composable
fun PokemonRow(monNationalNumber: Int = 230) {
    //region TV/Controller/Keyboard controls
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(
        targetValue = if (focused) 1.05f else 1f,
        animationSpec = tween(
            durationMillis = 150,
            easing = FastOutSlowInEasing
        ),
        label = "focusScale"
    )
    //endregion

    val context = LocalContext.current
    val locale = Locale.current.language


    val pokeData = remember {
        JSONObject(
            context.assets.open("monData/$monNationalNumber.json")
                .bufferedReader().use { it.readText() }
        )
    }

    val name = remember {
        try { pokeData.getJSONObject("names").get(locale) }
        catch (e: Exception) {
            try {
                pokeData.getJSONObject("names").get("en")
                Log.w("pokeJSON$monNationalNumber", "National name not found. Locale: $locale")
            } catch (e2: Exception) {
                error("""
                    Regional and english names for mon not found.
                    Exception while getting regional name: ${e.printStackTrace()}
                    Exception while getting english name: ${e2.printStackTrace()}
                """.trimIndent())
            }
        }
    }
    val type1 = remember {
        typeData.getJSONObject(pokeData.getString("type1")).get(locale)
    }
    val type2 = remember {
        if (!pokeData.isNull("type2"))
            typeData.getJSONObject(pokeData.getString("type2")).get(locale)
            else null
    }
    val monAsyncPainter: AsyncImagePainter = rememberAsyncImagePainter(model = "file:///android_asset/monImages/${monNationalNumber}.webp")
    val t1AsyncPainter = rememberAsyncImagePainter(
        model = ImageRequest.Builder(LocalContext.current)
            .data("file:///android_asset/typeImages/1.png")
            .build()
    )
    val t2AsyncPainter = rememberAsyncImagePainter(
        model = ImageRequest.Builder(LocalContext.current)
            .data("file:///android_asset/typeImages/2.png")
            .build()
    )


    /*
        TODO: Maybe just make it text?
     */


    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,

        modifier = Modifier
            .padding(start = 20.dp, end = 20.dp)
            .fillMaxWidth()

            //region TV/Controller/Keyboard Controls
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .focusable(interactionSource = interactionSource)
            //endregion
    ){
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painterResource(R.drawable.mon_state),
                null,
                Modifier
                    .height(with(LocalDensity.current) { 68.toDp() })
                    .width(with(LocalDensity.current) { 56.toDp() })
            )

            Text("$name")
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(
                verticalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier
                    .height(48.dp)
                    .width(72.dp)
            ) {
                Box(Modifier
                    .height(16.dp)
                    .width(72.dp)) {
                    Image(
                        painter = t1AsyncPainter,
                        contentDescription = null,
                        modifier = Modifier
                            .heightIn(16.dp)
                    )     // fixed height
                }
                Box(Modifier
                    .height(16.dp)
                    .width(72.dp)) {
                    Image(
                        painter = t2AsyncPainter,
                        contentDescription = null,
                        modifier = Modifier
                            .heightIn(16.dp)
                    )     // fixed height
                }

            }

            Box(Modifier.size(48.dp)) {
                Image(
                    painter = monAsyncPainter,
                    contentDescription = null,
                    modifier = Modifier
                        .width(48.dp)
                        .height(48.dp)
                )
            }
        }
    }
}