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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.unit.dp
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
        modifier = Modifier.systemBarsPadding().fillMaxSize()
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
    Surface(modifier = Modifier.fillMaxSize()) {
        PokedexAppLayout()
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

    val name: String = remember {
        try { pokeData.getJSONObject("names").getString(locale) } catch (e: Exception) {
            try {
                pokeData.getJSONObject("names").getString("en")
                Log.w("pokeJSON$monNationalNumber", "National name not found. Locale: $locale")
            } catch (e2: Exception) {
                error("""
                        Regional and english names for mon not found.
                        Exception while getting regional name: ${e.printStackTrace()}
                        Exception while getting english name: ${e2.printStackTrace()}
                    """.trimIndent())
            }
        }.toString()
    }
    val type1 = remember {
        typeData.getJSONObject(pokeData.getString("type1")).getString(locale)
    }
    val type2 = remember {
        if (!pokeData.isNull("type2"))
            typeData
                .getJSONObject(
                    pokeData.getString("type2")
                )
                .getString(locale)
            else ""
    }
    val monAsyncPainter: AsyncImagePainter = rememberAsyncImagePainter(
        model = "file:///android_asset/monImages/${monNationalNumber}.webp",
        imageLoader = ImageLoader.Builder(context).crossfade(50).build()
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly,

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
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start,
            modifier = Modifier.width(
                LocalWindowInfo.current.containerDpSize.width/4)
        ){
            Image(
                painterResource(R.drawable.mon_state),
                null,
                Modifier
                    .height(with(LocalDensity.current) { 68.toDp() })
                    .width(with(LocalDensity.current) { 56.toDp() })
            )

            Text(name)
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End,
            modifier = Modifier
                .width(LocalWindowInfo.current.containerDpSize.width/4)
        ) {
            Column(
                verticalArrangement = Arrangement.SpaceEvenly,
                horizontalAlignment = Alignment.End
            ) {
                Text(type1)
                if (!type2.equals("")) Text(type2)
            }

            Spacer(Modifier.width(5.dp))

            Box(Modifier.size(64.dp)) {
                Image(
                    painter = monAsyncPainter,
                    contentDescription = null,
                    modifier = Modifier
                        .width(64.dp)
                        .height(64.dp)
                )
            }
        }
    }
}