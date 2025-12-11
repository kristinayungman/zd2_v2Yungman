package com.example.zd2_v2

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import android.view.View
import android.widget.TextView
import android.view.LayoutInflater
import android.view.ViewGroup


class MoviesScreen : AppCompatActivity() {

    private lateinit var moviesRecyclerView: RecyclerView

    // База URL для Spoonacular API
    private val BASE_URL = "https://api.spoonacular.com"


    // API‑ключ
    private val API_KEY = "ce24c0260d674364b61134655766b48e"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_movies_screen)

        moviesRecyclerView = findViewById(R.id.moviesRecyclerView)
        moviesRecyclerView.layoutManager = LinearLayoutManager(this)

        loadRecipes()
    }

    private fun loadRecipes() {
        // Создаём Retrofit-клиент
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        // Получаем API-интерфейс
        val api = retrofit.create(SpoonacularApi::class.java)

        // Отправляем запрос: ищем рецепты со словом "pasta"
        val call = api.searchRecipes(API_KEY, "pasta", 10)

        call.enqueue(object : Callback<RecipeResponse> {
            override fun onResponse(call: Call<RecipeResponse>, response: Response<RecipeResponse>) {
                if (response.isSuccessful) {
                    val recipeResponse = response.body()
                    val recipes = recipeResponse?.results ?: emptyList()

                    // Создаём список названий
                    val titles = recipes.map { it.title }

                    // Настраиваем RecyclerView с адаптером
                    moviesRecyclerView.adapter = SimpleRecipeAdapter(titles)
                } else {
                    Toast.makeText(
                        this@MoviesScreen,
                        "Ошибка загрузки рецептов: ${response.code()}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(call: Call<RecipeResponse>, t: Throwable) {
                Toast.makeText(
                    this@MoviesScreen,
                    "Ошибка подключения: ${t.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }
}

// Интерфейс для api
interface SpoonacularApi {
    @GET("recipes/complexSearch")
    fun searchRecipes(
        @Query("apiKey") apiKey: String,
        @Query("query") query: String,
        @Query("number") number: Int
    ): Call<RecipeResponse>
}

// Данные рецепта
data class Recipe(
    val id: Int,
    val title: String
)

// Ответ от API
data class RecipeResponse(
    val results: List<Recipe>
)

// адаптер для RecyclerView
class SimpleRecipeAdapter(private val titles: List<String>) :
    RecyclerView.Adapter<SimpleRecipeAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val textView: TextView = itemView.findViewById(android.R.id.text1)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(android.R.layout.simple_list_item_1, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.textView.text = titles[position]
    }

    override fun getItemCount() = titles.size
}