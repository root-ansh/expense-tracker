package com.expense.tracker.data

import android.content.Context
import android.content.SharedPreferences
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.expense.tracker.commons.AppUtils
import com.expense.tracker.data.cache.cache_source.AppGeneratedExpenseCache
import com.expense.tracker.data.cache.impl.AppGeneratedExpenseCacheImpl
import com.expense.tracker.data.cache.entity.AppGeneratedExpenseEntity
import com.expense.tracker.data.cache.dao.AppGeneratedExpensesDao
import com.expense.tracker.data.cache.dao.ExpenseRemoteCacheDao
import com.expense.tracker.data.cache.entity.ExpenseRemoteCacheEntity
import com.expense.tracker.data.cache.cache_source.ExpensesRemoteCache
import com.expense.tracker.data.cache.impl.ExpensesRemoteCacheImpl
import com.expense.tracker.data.remote.service.ExpenseApi
import com.expense.tracker.data.remote.remote.ExpenseRemote
import com.expense.tracker.data.remote.impl.ExpenseRemoteImpl
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.Cache
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import timber.log.Timber
import java.util.concurrent.Executor
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

//todo : backedn : remove image from 50% ,small amount size

@Module
@InstallIn(SingletonComponent::class)
object NetworkDIModule{
    const val URL = "https://raw.githubusercontent.com/root-ansh/misc_test_server/refs/heads/master/expenses/backend.json"
    const val URL_BASE = "https://raw.githubusercontent.com/"
    const val URL_PATH = "/root-ansh/misc_test_server/refs/heads/master/expenses/backend.json"
    @Provides
    fun makeHttpCache(@ApplicationContext context: Context): Cache {
        return Cache(context.applicationContext.cacheDir, 5 * 1024 * 1024L)
    }

    @Provides
    fun makeOkHttpClient(cache: Cache): OkHttpClient {
        val logger = HttpLoggingInterceptor().also { it.level = HttpLoggingInterceptor.Level.BODY }
        return OkHttpClient.Builder()
            .cache(cache)
            .retryOnConnectionFailure(true)
            .addInterceptor(logger)
            .connectTimeout(3000, TimeUnit.SECONDS)
            .readTimeout(3000, TimeUnit.SECONDS)
            .hostnameVerifier { _, _ -> true }
            .build()
    }

    @Provides
    fun makeGson(): Gson {
        return GsonBuilder().create()
    }

    @Provides
    fun makeRetrofitService(gson: Gson, okHttp: OkHttpClient) : Retrofit {
        val gsonFactory = GsonConverterFactory.create(gson)
        return Retrofit.Builder()
            .baseUrl(URL_BASE)
            .client(okHttp)
            .addConverterFactory(gsonFactory)
            .build()
    }


    @Provides
    fun provideExpensesApi(retrofit: Retrofit): ExpenseApi {
        return retrofit.create(ExpenseApi::class.java)
    }

    @Provides
    fun provideExpensesRemote(service: ExpenseApi): ExpenseRemote {
        return ExpenseRemoteImpl(service)
    }


}


@Module
@InstallIn(SingletonComponent::class)
object CacheDiModule {
    object CacheConstants{
        const val DB_NAME = "app_db"
        const val PREF_NAME = "app_prefs"
        const val TABLE_EXPENSE_SERVERCACHE = "expense_remote_cache"
        const val TABLE_EXPENSE_ITEMS = "expense_user_items"
    }

    @Provides
    @Singleton
    fun provideSharedPreferences(@ApplicationContext context: Context): SharedPreferences {
        return context.getSharedPreferences(CacheConstants.PREF_NAME, Context.MODE_PRIVATE)
    }

    @Singleton
    @Provides
    fun providesRoomDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            CacheConstants.DB_NAME
        ).also {
            if(AppUtils.isDebug()){
                val executor: Executor = Executors.newSingleThreadExecutor()
                val queryCallback = RoomDatabase.QueryCallback { sqlQuery, bindArgs ->
                    val str = "Room DB: executed query: $sqlQuery with args: $bindArgs"
                    Timber.tag("ROOM_DB").v(str)
                }
                it.setQueryCallback(queryCallback, executor)
            }
        }
            .build()
    }

    @Provides
    fun providesExpenseServerCacheDao(appDB: AppDatabase): ExpenseRemoteCacheDao {
        return appDB.expenseServerCacheDao()
    }
    @Provides
    fun provideExpensesServerCache(dao: ExpenseRemoteCacheDao): ExpensesRemoteCache {
        return ExpensesRemoteCacheImpl(dao)
    }


    @Provides
    fun providesAppGenExpenseDao(appDB: AppDatabase): AppGeneratedExpensesDao {
        return appDB.appGenExpenseDao()
    }
    @Provides
    fun providesAppGenExpenseCache(dao: AppGeneratedExpensesDao): AppGeneratedExpenseCache {
        return AppGeneratedExpenseCacheImpl(dao)
    }

}


@Database(entities = [ExpenseRemoteCacheEntity::class, AppGeneratedExpenseEntity::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun expenseServerCacheDao(): ExpenseRemoteCacheDao
    abstract fun appGenExpenseDao(): AppGeneratedExpensesDao

}