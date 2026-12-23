package com.example.data.local

data class FamousLibrary(
    val id: Int,
    val name: String,
    val location: String,
    val foundedYear: String,
    val description: String,
    val highlight: String
)

val FamousLibrariesList = listOf(
    FamousLibrary(
        id = 1,
        name = "Triniti kolleji kutubxonasi",
        location = "Dublin, Irlandiya",
        foundedYear = "1592",
        description = "Mashhur 65 metrlik «Uzun zal» (Long Room) va qadimiy Kell kitobi bilan dunyoga tanilgan tarixiy kutubxona.",
        highlight = "200 mingdan ortiq qadimiy kitoblar"
    ),
    FamousLibrary(
        id = 2,
        name = "Kerbi kutubxonasi",
        location = "Pensilvaniya, AQSH",
        foundedYear = "1930",
        description = "Lafayet kollejidagi klassik me’morchilik va shinam o‘quv zallari bilan ajralib turadigan akademik kutubxona.",
        highlight = "Ilmiy tadqiqotlar uchun tinch maskan"
    ),
    FamousLibrary(
        id = 3,
        name = "Kongress kutubxonasi",
        location = "Vashington, AQSH",
        foundedYear = "1800",
        description = "Dunyodagi eng yirik kutubxonalardan biri bo‘lib, yuz milliondan ortiq kitob, xarita va qo‘lyozmalarni saqlaydi.",
        highlight = "470 dan ortiq tilda noyob fond"
    ),
    FamousLibrary(
        id = 4,
        name = "Belarus milliy kutubxonasi",
        location = "Minsk, Belarus",
        foundedYear = "1922",
        description = "Zamonaviy rombokuboktaedr (olmos) shaklidagi binosi va kechki LED chiroqlari bilan mashhur madaniy markaz.",
        highlight = "Olmos shaklidagi zamonaviy me’morchilik"
    ),
    FamousLibrary(
        id = 5,
        name = "Avliyo Gall kutubxonasi",
        location = "Sankt-Gallen, Shveytsariya",
        foundedYear = "719",
        description = "Dunyodagi eng qadimiy monastir kutubxonalaridan biri; barokko uslubidagi oltin bezakli zali bilan UNESCO ro‘yxatida.",
        highlight = "O‘rta asrlarga oid nodir qo‘lyozmalar"
    )
)
