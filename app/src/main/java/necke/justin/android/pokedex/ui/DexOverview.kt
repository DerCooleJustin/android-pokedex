package necke.justin.android.pokedex.ui

import android.annotation.SuppressLint
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.ImageLoader
import coil.compose.AsyncImagePainter
import coil.compose.rememberAsyncImagePainter
import necke.justin.android.pokedex.Common
import necke.justin.android.pokedex.R
import necke.justin.android.pokedex.typeData
import org.json.JSONArray
import org.json.JSONObject


@SuppressLint("LocalContextResourcesRead")
@Composable
fun DexOverview(navController: NavController) {
    var gen by remember { mutableIntStateOf(1) }
    var game by remember {mutableIntStateOf(0)}

    val context = LocalContext.current

    typeData =  JSONObject(Common.getRawAsset("typeData.json", context))

    val pokedex: JSONArray = Common.getDexEntries(gen,game,context)

    val mons: List<Int> = List(pokedex.length()) {i ->
        pokedex.getInt(i)
    }

    Box{
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .systemBarsPadding()
                .fillMaxSize()
        ) {
            items (mons) { mon ->
                PokemonRow(mon, navController)
            }
        }

        Box(
            modifier = Modifier.padding(top = 20.dp, end = 20.dp).fillMaxWidth(),
            contentAlignment = Alignment.CenterEnd
        ) {
            SettingsMenu(
                onPokedexChange = { newGen, newGame ->
                    gen = newGen
                    game = newGame
                }
            )
        }
    }
}

@Composable
fun PokemonRow(monNationalNumber: Int, navController: NavController) {
    val context: Context = LocalContext.current
    val locale = Locale.current.language

    //region Load mon Data

    //Load the JSON Object of this pokemon
    val pokeData = JSONObject(Common.getRawAsset("monData/$monNationalNumber.json", context))

    //Fetch the mons name in the users locale. If that fails, load in english. If that fails, abort with logcat error message
    val name: String = Common.getLocalMonName(pokeData, locale, monNationalNumber)

    //Fetch the mons types, already localized
    val types: Array<String?> =  Common.getLocalMonTypes(pokeData, locale, monNationalNumber)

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
                navController.navigate("details/$monNationalNumber")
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

@Composable fun SettingsMenu(onPokedexChange: (Int, Int) -> Unit){
    var expanded by remember { mutableStateOf(false) }
    var showingDexChooser by remember { mutableStateOf(false) }

    val context = LocalContext.current

    Box{
        IconButton({expanded = !expanded}) {
            Icon(
                painterResource(R.drawable.ic_settings),
                "Settings"
            )
        }

        DropdownMenu(expanded, {expanded = false}) {
            DropdownMenuItem(
                text = { Text("Choose a Pokedex") },
                onClick = {
                    showingDexChooser = true
                    expanded = false
                })
            DropdownMenuItem(
                text = { Text("Other settings") },
                onClick = {
                    Toast
                        .makeText(context, "There's nothing here yet", Toast.LENGTH_SHORT)
                        .show()
                    expanded = false
                })
        }

        if (showingDexChooser) DexChooseMenu(
            {showingDexChooser = false},
            { gen, dex ->
                onPokedexChange(gen, dex)
                showingDexChooser = false
            }
        )
    }
}