package com.example.lab8 // Переконайтеся, що це ваш пакет

import android.graphics.Color
import android.os.Bundle
import android.view.ContextMenu
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.AbsListView
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar // Обов'язковий імпорт для Toolbar

class MainActivity : AppCompatActivity() {

    private lateinit var tvContext: TextView
    private lateinit var listView: ListView
    private lateinit var listAdapter: ArrayAdapter<String>

    // Дані для ListView (Завдання 4)
    private val listItems = mutableListOf(
        "Елемент 1", "Елемент 2", "Елемент 3", "Елемент 4",
        "Елемент 5", "Елемент 6", "Елемент 7"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // --- ВИПРАВЛЕННЯ: Ініціалізація Toolbar ---
        // Знаходимо Toolbar у макеті
        val toolbar: Toolbar = findViewById(R.id.toolbar)
        // Встановлюємо його як головний ActionBar. Це критично важливо.
        setSupportActionBar(toolbar)
        // --- Кінець виправлення ---

        // --- Завдання 3: Налаштування Context Menu ---
        tvContext = findViewById(R.id.tv_context_menu)
        registerForContextMenu(tvContext) // Реєстрація для довгого натискання

        // --- Завдання 4: Налаштування ListView та Contextual Action Mode (CAM) ---
        listView = findViewById(R.id.list_view_cam)
        // Використовуємо simple_list_item_activated_1 для відображення стану вибору
        listAdapter = ArrayAdapter(this, android.R.layout.simple_list_item_activated_1, listItems)
        listView.adapter = listAdapter
        listView.choiceMode = ListView.CHOICE_MODE_MULTIPLE_MODAL
        listView.setMultiChoiceModeListener(camListener) // Підключення слухача CAM
    }

    // -----------------------------------------------------------------
    // ЗАВДАННЯ 1: OPTIONS MENU (Меню опцій)
    // -----------------------------------------------------------------

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        // Надуваємо меню; це додає елементи до Toolbar (нашого нового ActionBar).
        menuInflater.inflate(R.menu.options_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        // Обробка натискань на елементи Options Menu
        when (item.itemId) {
            R.id.opt_add -> showToast("Натиснуто: Додати")
            R.id.opt_save -> showToast("Натиснуто: Зберегти")
            R.id.opt_delete -> showToast("Натиснуто: Видалити")
            R.id.opt_share -> showToast("Натиснуто: Поділитись")
            R.id.opt_sort -> {
                // --- ЗАВДАННЯ 2: POPUP MENU ---
                // Знаходимо "якір" для Popup.
                // Використовуємо findViewById для іконки сортування, якщо вона є,
                // або tvContext як запасний варіант.
                val anchorView = findViewById<View>(R.id.opt_sort) ?: tvContext
                showPopupMenu(anchorView) // Виклик Popup
                return true
            }
            else -> return super.onOptionsItemSelected(item)
        }
        return true
    }

    // -----------------------------------------------------------------
    // ЗАВДАННЯ 2: POPUP MENU (Підменю)
    // -----------------------------------------------------------------

    private fun showPopupMenu(anchorView: View) {
        val popup = PopupMenu(this, anchorView)
        popup.menuInflater.inflate(R.menu.popup_menu, popup.menu)

        // Обробка натискань на елементи Popup Menu
        popup.setOnMenuItemClickListener { menuItem ->
            val title = menuItem.title
            showToast("Сортування: $title")
            true
        }
        popup.show()
    }


    // -----------------------------------------------------------------
    // ЗАВДАННЯ 3: CONTEXT MENU (Плаваюче контекстне меню)
    // -----------------------------------------------------------------

    override fun onCreateContextMenu(menu: ContextMenu, v: View, menuInfo: ContextMenu.ContextMenuInfo?) {
        super.onCreateContextMenu(menu, v, menuInfo)
        // Перевіряємо, чи меню викликано для нашого TextView
        if (v.id == R.id.tv_context_menu) {
            menuInflater.inflate(R.menu.context_menu, menu)
            menu.setHeaderTitle("Виберіть колір тексту:")
        }
    }

    override fun onContextItemSelected(item: MenuItem): Boolean {
        // Обробка натискань на елементи Context Menu
        when (item.itemId) {
            R.id.ctx_color_red -> tvContext.setTextColor(Color.RED)
            R.id.ctx_color_green -> tvContext.setTextColor(Color.GREEN)
            R.id.ctx_color_blue -> tvContext.setTextColor(Color.BLUE)
            R.id.ctx_color_yellow -> tvContext.setTextColor(Color.YELLOW)
            R.id.ctx_color_black -> tvContext.setTextColor(Color.BLACK)
            else -> return super.onContextItemSelected(item)
        }
        return true
    }


    // -----------------------------------------------------------------
    // ЗАВДАННЯ 4: CONTEXTUAL ACTION MODE (CAM)
    // -----------------------------------------------------------------

    private val camListener = object : AbsListView.MultiChoiceModeListener {

        override fun onCreateActionMode(mode: android.view.ActionMode, menu: Menu): Boolean {
            // Надуваємо меню для CAM
            mode.menuInflater.inflate(R.menu.cam_menu, menu)
            mode.title = "Вибрано: 0"
            return true // Повертаємо true, щоб активувати CAM
        }

        override fun onPrepareActionMode(mode: android.view.ActionMode, menu: Menu): Boolean {
            return false // Нічого не готуємо
        }

        override fun onActionItemClicked(mode: android.view.ActionMode, item: MenuItem): Boolean {
            // Обробка натискань на елементи CAM
            val checkedPositions = listView.checkedItemPositions

            when (item.itemId) {
                R.id.cam_style_bold, R.id.cam_style_italic, R.id.cam_style_normal -> {
                    // Зміна стилю (імітується зміною тексту)
                    for (i in 0 until listAdapter.count) {
                        if (checkedPositions.get(i)) {
                            // Очищуємо текст від старих стилів
                            var currentText = listItems[i]
                                .replace(" (Жирний)", "")
                                .replace(" (Курсив)", "")

                            // Додаємо новий суфікс стилю
                            val styleSuffix = when(item.itemId) {
                                R.id.cam_style_bold -> " (Жирний)"
                                R.id.cam_style_italic -> " (Курсив)"
                                else -> "" // Звичайний
                            }
                            listItems[i] = currentText + styleSuffix
                        }
                    }
                    showToast("Стиль змінено")
                }
                R.id.cam_delete_item -> {
                    // Видалення вибраних елементів
                    val itemsToRemove = mutableListOf<String>()
                    // Ітеруємо у зворотному порядку, щоб уникнути проблем з індексами
                    for (i in listAdapter.count - 1 downTo 0) {
                        if (checkedPositions.get(i)) {
                            itemsToRemove.add(listItems[i])
                        }
                    }
                    listItems.removeAll(itemsToRemove)
                    showToast("${itemsToRemove.size} елементів видалено")
                }
                R.id.cam_share_item -> {
                    showToast("Поділитись...")
                }
                else -> return false
            }

            listAdapter.notifyDataSetChanged() // Оновлюємо ListView
            mode.finish() // Закриваємо режим CAM після виконання дії
            return true
        }

        override fun onDestroyActionMode(mode: android.view.ActionMode) {
            // Викликається при виході з CAM
        }

        override fun onItemCheckedStateChanged(mode: android.view.ActionMode, position: Int, id: Long, checked: Boolean) {
            // Оновлюємо заголовок CAM кількістю вибраних елементів
            val checkedCount = listView.checkedItemCount
            mode.title = "Вибрано: $checkedCount"
        }
    }

    // Допоміжна функція для Toast
    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}