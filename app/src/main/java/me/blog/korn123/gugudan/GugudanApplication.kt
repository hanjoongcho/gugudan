package me.blog.korn123.gugudan

import android.app.Application
import me.blog.korn123.gugudan.data.DefaultTableMasteryRepository
import me.blog.korn123.gugudan.data.DefaultWrongAnswerRepository
import me.blog.korn123.gugudan.data.TableMasteryRepository
import me.blog.korn123.gugudan.data.WrongAnswerRepository
import me.blog.korn123.gugudan.data.local.GugudanDatabase

class GugudanApplication : Application() {
    val wrongAnswerRepository: WrongAnswerRepository by lazy {
        DefaultWrongAnswerRepository(GugudanDatabase.getInstance(this).wrongAnswerDao())
    }

    val tableMasteryRepository: TableMasteryRepository by lazy {
        DefaultTableMasteryRepository(GugudanDatabase.getInstance(this).tableMasteryDao())
    }
}
