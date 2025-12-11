package com.example.zd2_v2



import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.room.*
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import java.util.*

// 1. Entity  аннотация (класс представляет структуру  таблицу БД)
@Entity(tableName = "chats")
data class Chat(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String
)

// 2. Dao аннотация, обозначающая интерфейс для доступа к данным.
@Dao
interface ChatDao {
    @Query("SELECT * FROM chats ORDER BY name ASC")
    fun getAllChats(): Flow<List<Chat>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChat(chat: Chat)

    @Delete
    suspend fun deleteChat(chat: Chat)
}

// 3. Database  аннотация(указывающая на класс БД.)
@Database(entities = [Chat::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun chatDao(): ChatDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "chat_database"
                )
                    .fallbackToDestructiveMigration()
                    .allowMainThreadQueries()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

// 4. ViewModel
class ChatViewModel(private val chatDao: ChatDao) : ViewModel() {
    private val _allChats = MutableLiveData<List<Chat>>()
    val allChats: LiveData<List<Chat>> = _allChats

    init {
        loadChats()
    }

    private fun loadChats() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                chatDao.getAllChats().catch { e ->
                    // Обработка ошибок
                    e.printStackTrace()
                }.collect { chats ->
                    _allChats.postValue(chats ?: emptyList())
                }
            } catch (e: Exception) {
                e.printStackTrace()
                _allChats.postValue(emptyList())
            }
        }
    }

    fun insertChat(name: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                chatDao.insertChat(Chat(name = name))
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun deleteChat(chat: Chat) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                chatDao.deleteChat(chat)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}

// Factory для ViewModel
class ChatViewModelFactory(private val chatDao: ChatDao) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ChatViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ChatViewModel(chatDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

// Адаптер для ListView
class ChatListAdapter(
    context: Context,
    private var chats: List<Chat>
) : ArrayAdapter<Chat>(context, 0, chats) {

    private val layoutInflater = LayoutInflater.from(context)

    override fun getCount(): Int = chats.size

    override fun getItem(position: Int): Chat = chats[position]

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: layoutInflater.inflate(R.layout.item_chat, parent, false)
        val chat = getItem(position)
        view.findViewById<TextView>(R.id.chatName).text = chat.name
        return view
    }

    fun updateData(newChats: List<Chat>) {
        try {
            chats = newChats ?: emptyList()
            clear()
            addAll(chats)
            notifyDataSetChanged()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}

// 5. Основная Activity
class ChatListScreen : AppCompatActivity() {

    private lateinit var viewModel: ChatViewModel
    private lateinit var listView: ListView
    private lateinit var addButton: Button
    private lateinit var adapter: ChatListAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat_list_screen)

        try {
            listView = findViewById(R.id.chatListView)
            addButton = findViewById(R.id.addButton)

            // Инициализация ViewModel
            val db = AppDatabase.getDatabase(applicationContext)
            val chatDao = db.chatDao()
            viewModel = ViewModelProvider(
                this,
                ChatViewModelFactory(chatDao)
            )[ChatViewModel::class.java]

            // Настройка адаптера с пустым списком
            adapter = ChatListAdapter(this, emptyList())
            listView.adapter = adapter

            // Наблюдение за данными
            viewModel.allChats.observe(this) { chats ->
                chats?.let {
                    adapter.updateData(it)
                } ?: run {
                    adapter.updateData(emptyList())
                }
            }

            // Кнопка добавления
            addButton.setOnClickListener {
                try {
                    val newName = "Чат ${UUID.randomUUID().toString().substring(0, 5)}"
                    viewModel.insertChat(newName)
                    Snackbar.make(it, "Чат добавлен", Snackbar.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    e.printStackTrace()
                    Snackbar.make(it, "Ошибка при добавлении чата", Snackbar.LENGTH_SHORT).show()
                }
            }

            // Удаление с подтверждением
            listView.onItemClickListener = AdapterView.OnItemClickListener { _, _, position, _ ->
                try {
                    val selectedChat = adapter.getItem(position)
                    AlertDialog.Builder(this)
                        .setTitle("Удалить чат?")
                        .setMessage("Удалить «${selectedChat.name}»?")
                        .setPositiveButton("Да") { _, _ ->
                            viewModel.deleteChat(selectedChat)
                            Snackbar.make(listView, "Чат удалён", Snackbar.LENGTH_SHORT).show()
                        }
                        .setNegativeButton("Нет", null)
                        .show()
                } catch (e: Exception) {
                    e.printStackTrace()
                    Snackbar.make(listView, "Ошибка при удалении чата", Snackbar.LENGTH_SHORT).show()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            // Показываем сообщение об ошибке пользователю
            Toast.makeText(this, "Ошибка инициализации: ${e.message}", Toast.LENGTH_LONG).show()
            finish()
        }
    }
}