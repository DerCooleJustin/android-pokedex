package necke.justin.android.pokedex

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object Common{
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

    fun getRawAsset(fileName: String, context: Context): String {
        return context.assets.open(fileName).bufferedReader().use { it.readText() }
    }

    fun getDexEntries(gen: Int, gameNumber: Int, context: Context): JSONArray {
        //return JSONArray(getRawAsset("dexs/${gen}/${gameNumber}.json", context))
        val genList = JSONObject(getRawAsset("dexs/dexs.json", context))
        val dexList = genList.getJSONArray(gen.toString())
        val dex = dexList.getJSONObject(gameNumber)
        val dexFileName = dex.getString("dex")
        return JSONArray(getRawAsset("dexs/${dexFileName}.json", context))
    }
}