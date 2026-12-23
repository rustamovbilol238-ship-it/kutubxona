package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.util.PasswordHasher

@Database(
    entities = [
        UserEntity::class,
        BookEntity::class,
        ReadingProgressEntity::class,
        FavoriteEntity::class,
        ReservationEntity::class,
        CartItemEntity::class,
        OrderEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun bookDao(): BookDao
    abstract fun progressDao(): ProgressDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun reservationDao(): ReservationDao
    abstract fun cartDao(): CartDao
    abstract fun orderDao(): OrderDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "kutubxona_luxury.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

object SeedData {
    fun demoUsers(): List<UserEntity> = listOf(
        UserEntity(
            name = "Admin (Bilol)",
            email = "admin@library.uz",
            passwordHash = PasswordHasher.hash("Admin123!"),
            role = "admin"
        ),
        UserEntity(
            name = "Kitobxon (Ali)",
            email = "user@library.uz",
            passwordHash = PasswordHasher.hash("User123!"),
            role = "user"
        )
    )

    fun initialBooks(): List<BookEntity> = listOf(
        BookEntity(
            title = "O‘tkan kunlar",
            author = "Abdulla Qodiriy",
            genre = "Badiiy adabiyot",
            description = "Otabek va Kumush muhabbati hamda XIX asr Turkiston hayotini yorituvchi o‘zbek adabiyotining ilk yirik romani.",
            pageCount = 448,
            priceUzs = 42_000,
            totalCopies = 5,
            availableCopies = 5,
            isFeatured = true
        ),
        BookEntity(
            title = "Ikki eshik orasi",
            author = "O‘tkir Hoshimov",
            genre = "Badiiy adabiyot",
            description = "Urush va undan keyingi yillarda insonlarning matonati, sadoqati va taqdirlari haqidagi ta’sirli asar.",
            pageCount = 512,
            priceUzs = 48_000,
            coverKey = "seed_cover_4",
            totalCopies = 4,
            availableCopies = 4,
            isFeatured = true
        ),
        BookEntity(
            title = "Odam bo‘lish qiyin",
            author = "O‘lmas Umarbekov",
            genre = "Psixologiya",
            description = "Yoshlik, muhabbat, vijdon va insoniy burch haqida chuqur falsafiy mulohazalarga boy roman.",
            pageCount = 336,
            priceUzs = 36_000,
            coverKey = "seed_cover_3",
            totalCopies = 3,
            availableCopies = 3,
            isFeatured = true
        ),
        BookEntity(
            title = "Binafsha shu’lasi",
            author = "Zamonaviy nasr",
            genre = "Badiiy adabiyot",
            description = "Tuyg‘ular nozikligi, hayot sinovlari va umid chiroqlari haqidagi zamonaviy badiiy asar.",
            pageCount = 264,
            priceUzs = 32_000,
            coverKey = "seed_cover_1",
            totalCopies = 3,
            availableCopies = 3
        ),
        BookEntity(
            title = "Xatolaring bilan sevaman",
            author = "Zamonaviy psixologiya",
            genre = "Psixologiya",
            description = "O‘zini va yaqinlarini boricha qabul qilish, munosabatlardagi samimiyat va ichki xotirjamlik haqida.",
            pageCount = 248,
            priceUzs = 34_000,
            coverKey = "seed_cover_2",
            totalCopies = 3,
            availableCopies = 3
        ),
        BookEntity(
            title = "Yulduzli tunlar",
            author = "Pirimqul Qodirov",
            genre = "Tarix",
            description = "Buyuk shoir va sarkarda Zahiriddin Muhammad Boburning hayoti va saltanati haqidagi tarixiy roman.",
            pageCount = 528,
            priceUzs = 52_000,
            totalCopies = 3,
            availableCopies = 3
        ),
        BookEntity(
            title = "Avlodlar dovoni",
            author = "Pirimqul Qodirov",
            genre = "Tarix",
            description = "Boburiylar sulolasi, Humoyun va Akbar davridagi siyosiy hamda madaniy jarayonlar tasviri.",
            pageCount = 496,
            priceUzs = 49_000,
            totalCopies = 3,
            availableCopies = 3
        ),
        BookEntity(
            title = "Ulug‘bek xazinasi",
            author = "Odil Yoqubov",
            genre = "Tarix",
            description = "Mirzo Ulug‘bekning ilm-fan yo‘lidagi fidoyiligi va Samarqand rasadxonasi taqdiriga bag‘ishlangan roman.",
            pageCount = 416,
            priceUzs = 44_000,
            totalCopies = 3,
            availableCopies = 3
        ),
        BookEntity(
            title = "Ko‘hna dunyo",
            author = "Odil Yoqubov",
            genre = "Tarix",
            description = "Abu Ali ibn Sino va Abu Rayhon Beruniy zamonasi haqidagi teran tarixiy asar.",
            pageCount = 384,
            priceUzs = 41_000,
            totalCopies = 3,
            availableCopies = 3
        ),
        BookEntity(
            title = "Navoiy",
            author = "Oybek",
            genre = "Tarix",
            description = "Buyuk mutafakkir Alisher Navoiy hayoti, ijodi va adolat uchun kurashi haqidagi mumtoz roman.",
            pageCount = 460,
            priceUzs = 45_000,
            totalCopies = 3,
            availableCopies = 3
        ),
        BookEntity(
            title = "Qutlug‘ qon",
            author = "Oybek",
            genre = "Badiiy adabiyot",
            description = "O‘tgan asr boshlaridagi ijtimoiy hayot va xalq uyg‘onishini aks ettirgan roman.",
            pageCount = 408,
            priceUzs = 39_000,
            totalCopies = 3,
            availableCopies = 3
        ),
        BookEntity(
            title = "Mehrobdan chayon",
            author = "Abdulla Qodiriy",
            genre = "Badiiy adabiyot",
            description = "Anvar va Ra’no muhabbati orqali saroy fitnalari hamda adolat mavzularini yorituvchi asar.",
            pageCount = 368,
            priceUzs = 38_000,
            totalCopies = 3,
            availableCopies = 3
        ),
        BookEntity(
            title = "Kecha va kunduz",
            author = "Cho‘lpon",
            genre = "Badiiy adabiyot",
            description = "Zebi taqdiri misolida ma’rifat, erkinlik va milliy uyg‘onish g‘oyalarini tarannum etuvchi roman.",
            pageCount = 352,
            priceUzs = 37_000,
            totalCopies = 2,
            availableCopies = 2
        ),
        BookEntity(
            title = "Shum bola",
            author = "G‘afur G‘ulom",
            genre = "Badiiy adabiyot",
            description = "Quvnoq, ziyrak va sarguzashtsevar bolakayning unutilmas hayotiy hikoyalari.",
            pageCount = 224,
            priceUzs = 28_000,
            totalCopies = 4,
            availableCopies = 4
        ),
        BookEntity(
            title = "Sarob",
            author = "Abdulla Qahhor",
            genre = "Psixologiya",
            description = "Saidiy obrazida insonning ichki ziddiyatlari, orzu va haqiqat to‘qnashuvi mahorat bilan ochilgan.",
            pageCount = 288,
            priceUzs = 33_000,
            totalCopies = 3,
            availableCopies = 3
        ),
        BookEntity(
            title = "O‘tmishdan ertaklar",
            author = "Abdulla Qahhor",
            genre = "Ta'lim",
            description = "Yozuvchining bolalik xotiralari, hayot saboqlari va chuqur hikmatga boy qissasi.",
            pageCount = 216,
            priceUzs = 27_000,
            totalCopies = 3,
            availableCopies = 3
        ),
        BookEntity(
            title = "Dunyoning ishlari",
            author = "O‘tkir Hoshimov",
            genre = "Badiiy adabiyot",
            description = "Ona mehri, soddalik va mehr-oqibat haqidagi yurakka yaqin hikoyalar turkumi.",
            pageCount = 272,
            priceUzs = 31_000,
            totalCopies = 3,
            availableCopies = 3
        ),
        BookEntity(
            title = "Bahor qaytmaydi",
            author = "O‘tkir Hoshimov",
            genre = "Badiiy adabiyot",
            description = "Iste’dod, kibr va muhabbat sinovlari haqida dramatik qissa.",
            pageCount = 240,
            priceUzs = 29_000,
            totalCopies = 3,
            availableCopies = 3
        ),
        BookEntity(
            title = "Sariq devni minib",
            author = "Xudoyberdi To‘xtaboyev",
            genre = "Fantastika",
            description = "Hoshimjonning sehrli qalpoqchasi va qiziqarli fantastik sarguzashtlari haqidagi sevimli asar.",
            pageCount = 312,
            priceUzs = 30_000,
            totalCopies = 3,
            availableCopies = 3
        ),
        BookEntity(
            title = "Shaytanat",
            author = "Tohir Malik",
            genre = "Badiiy adabiyot",
            description = "Keskin syujetli, adolat va insoniylik sinovlarini ko‘rsatuvchi mashhur detektiv roman.",
            pageCount = 560,
            priceUzs = 56_000,
            totalCopies = 3,
            availableCopies = 3
        )
    )
}
