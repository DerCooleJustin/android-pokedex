package necke.justin.android.pokedex

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import necke.justin.android.pokedex.ui.DetailView
import necke.justin.android.pokedex.ui.DexChooser
import necke.justin.android.pokedex.ui.DexOverview
import necke.justin.android.pokedex.ui.theme.PokédexTheme
import org.json.JSONObject

lateinit var typeData: JSONObject

class ActivityLoader : ComponentActivity() {
    var gen: Int = 1
    var dex: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        PokedexDataStore.init(this)

        setContent {
            val navController: NavHostController = rememberNavController()
            PokédexTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = colorScheme.background) {
                    Box(Modifier.systemBarsPadding()) {
                        NavHost(navController, startDestination = "dexOverview") {
                            composable("dexOverview") { DexOverview(navController, gen, dex) }
                            composable(
                                route = "details/{id}",
                                arguments = listOf(navArgument("id") { type = NavType.IntType })
                            ) { DetailView(it.arguments!!.getInt("id")) }
                            composable("chooseDex") {
                                DexChooser(
                                    LocalActivity.current as ActivityLoader,
                                    navController
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    internal fun setDex(gen: Int, dex: Int) {
        this.gen = gen
        this.dex = dex
    }
}