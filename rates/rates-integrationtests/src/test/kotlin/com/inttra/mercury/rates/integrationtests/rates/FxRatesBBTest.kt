package com.inttra.mercury.rates.integrationtests.rates

import com.inttra.mercury.rates.integrationtests.BlackBoxRule
import com.inttra.mercury.rates.integrationtests.functions.FxRatesFunctions
import com.inttra.mercury.rates.integrationtests.functions.shouldBe
import com.inttra.mercury.rates.integrationtests.functions.toJson
import io.restassured.RestAssured
import io.restassured.parsing.Parser
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.data.Offset
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class FxRatesBBTest {
    @get:Rule
    val bbRule = BlackBoxRule()

    @Before
    fun setUp() {
        RestAssured.baseURI = bbRule.applicationUrl()
        RestAssured.defaultParser = Parser.JSON
    }

    @Test
    fun `should return 1 fx rate for base currency`() {
        //given/when
        FxRatesFunctions.getFxRate("USD") {
            //then
            assertThat(extract().body().`as`(Double::class.java)).isEqualTo(1.0)
        }
    }

    @Test
    fun `should return USD per currency fx rate for base currency`() {
        //given/when
        FxRatesFunctions.getFxRate("EUR") {
            //then
            assertThat(extract().body().`as`(Double::class.java)).isEqualTo(1.17, Offset.offset(0.001))
        }
    }

    @Test
    fun `should return 400 for non existing currency`() {
        //given/when
        FxRatesFunctions.getFxRate("NON EXISTING") {
            //then
            statusCode(400)
            assertThat(extract().body().asString()).contains("path param currency must be one of")
        }
    }

    @Test
    fun `should return all supported fx rates`() {
        //given/when
        val fxRates = FxRatesFunctions.getAllFxRates()

        //then
        fxRates.toJson() shouldBe """
            {
              "fxRateList": [
                {
                  "currencyCode": "USD",
                  "currencyName": "US Dollar",
                  "usdPerUnit": 1.0,
                  "unitsPerUsd": 1.0
                },
                {
                  "currencyCode": "EUR",
                  "currencyName": "Euro",
                  "usdPerUnit": 1.1699418032,
                  "unitsPerUsd": 0.8547433704
                },
                {
                  "currencyCode": "GBP",
                  "currencyName": "British Pound",
                  "usdPerUnit": 1.3130287506,
                  "unitsPerUsd": 0.7615979464
                },
                {
                  "currencyCode": "INR",
                  "currencyName": "Indian Rupee",
                  "usdPerUnit": 0.0145671299,
                  "unitsPerUsd": 68.6477024474
                },
                {
                  "currencyCode": "AUD",
                  "currencyName": "Australian Dollar",
                  "usdPerUnit": 0.7400585461,
                  "unitsPerUsd": 1.3512444459
                },
                {
                  "currencyCode": "CAD",
                  "currencyName": "Canadian Dollar",
                  "usdPerUnit": 0.7671603911,
                  "unitsPerUsd": 1.3035083818
                },
                {
                  "currencyCode": "SGD",
                  "currencyName": "Singapore Dollar",
                  "usdPerUnit": 0.7341930856,
                  "unitsPerUsd": 1.3620395229
                },
                {
                  "currencyCode": "CHF",
                  "currencyName": "Swiss Franc",
                  "usdPerUnit": 1.0091584175,
                  "unitsPerUsd": 0.9909246979
                },
                {
                  "currencyCode": "MYR",
                  "currencyName": "Malaysian Ringgit",
                  "usdPerUnit": 0.2465005247,
                  "unitsPerUsd": 4.0567864968
                },
                {
                  "currencyCode": "JPY",
                  "currencyName": "Japanese Yen",
                  "usdPerUnit": 0.0090071897,
                  "unitsPerUsd": 111.0224196488
                },
                {
                  "currencyCode": "CNY",
                  "currencyName": "Chinese Yuan Renminbi",
                  "usdPerUnit": 0.1466154763,
                  "unitsPerUsd": 6.8205623675
                },
                {
                  "currencyCode": "NZD",
                  "currencyName": "New Zealand Dollar",
                  "usdPerUnit": 0.6815798835,
                  "unitsPerUsd": 1.467179452
                },
                {
                  "currencyCode": "THB",
                  "currencyName": "Thai Baht",
                  "usdPerUnit": 0.0300343837,
                  "unitsPerUsd": 33.2951729721
                },
                {
                  "currencyCode": "HUF",
                  "currencyName": "Hungarian Forint",
                  "usdPerUnit": 0.0036329486,
                  "unitsPerUsd": 275.2585033272
                },
                {
                  "currencyCode": "AED",
                  "currencyName": "Emirati Dirham",
                  "usdPerUnit": 0.2722940776,
                  "unitsPerUsd": 3.6725
                },
                {
                  "currencyCode": "HKD",
                  "currencyName": "Hong Kong Dollar",
                  "usdPerUnit": 0.1274178364,
                  "unitsPerUsd": 7.8481947921
                },
                {
                  "currencyCode": "MXN",
                  "currencyName": "Mexican Peso",
                  "usdPerUnit": 0.0539089525,
                  "unitsPerUsd": 18.5497946683
                },
                {
                  "currencyCode": "ZAR",
                  "currencyName": "South African Rand",
                  "usdPerUnit": 0.0760365525,
                  "unitsPerUsd": 13.1515694369
                },
                {
                  "currencyCode": "PHP",
                  "currencyName": "Philippine Piso",
                  "usdPerUnit": 0.0188304766,
                  "unitsPerUsd": 53.1054002844
                },
                {
                  "currencyCode": "SEK",
                  "currencyName": "Swedish Krona",
                  "usdPerUnit": 0.1140167883,
                  "unitsPerUsd": 8.7706382089
                },
                {
                  "currencyCode": "IDR",
                  "currencyName": "Indonesian Rupiah",
                  "usdPerUnit": 6.94222E-5,
                  "unitsPerUsd": 14404.6219078845
                },
                {
                  "currencyCode": "SAR",
                  "currencyName": "Saudi Arabian Riyal",
                  "usdPerUnit": 0.2666666667,
                  "unitsPerUsd": 3.75
                },
                {
                  "currencyCode": "BRL",
                  "currencyName": "Brazilian Real",
                  "usdPerUnit": 0.2695941031,
                  "unitsPerUsd": 3.7092799451
                },
                {
                  "currencyCode": "TRY",
                  "currencyName": "Turkish Lira",
                  "usdPerUnit": 0.2051140445,
                  "unitsPerUsd": 4.8753365593
                },
                {
                  "currencyCode": "KES",
                  "currencyName": "Kenyan Shilling",
                  "usdPerUnit": 0.0099550156,
                  "unitsPerUsd": 100.4518764982
                },
                {
                  "currencyCode": "KRW",
                  "currencyName": "South Korean Won",
                  "usdPerUnit": 8.950853E-4,
                  "unitsPerUsd": 1117.2120016109
                },
                {
                  "currencyCode": "EGP",
                  "currencyName": "Egyptian Pound",
                  "usdPerUnit": 0.0558730557,
                  "unitsPerUsd": 17.8977145183
                },
                {
                  "currencyCode": "IQD",
                  "currencyName": "Iraqi Dinar",
                  "usdPerUnit": 8.385667E-4,
                  "unitsPerUsd": 1192.5110319005
                },
                {
                  "currencyCode": "NOK",
                  "currencyName": "Norwegian Krone",
                  "usdPerUnit": 0.1227338876,
                  "unitsPerUsd": 8.1477089936
                },
                {
                  "currencyCode": "KWD",
                  "currencyName": "Kuwaiti Dinar",
                  "usdPerUnit": 3.3006303893,
                  "unitsPerUsd": 0.3029724271
                },
                {
                  "currencyCode": "RUB",
                  "currencyName": "Russian Ruble",
                  "usdPerUnit": 0.0160724987,
                  "unitsPerUsd": 62.2180792291
                },
                {
                  "currencyCode": "DKK",
                  "currencyName": "Danish Krone",
                  "usdPerUnit": 0.1570533548,
                  "unitsPerUsd": 6.3672629033
                },
                {
                  "currencyCode": "PKR",
                  "currencyName": "Pakistani Rupee",
                  "usdPerUnit": 0.0077489352,
                  "unitsPerUsd": 129.0499881893
                },
                {
                  "currencyCode": "ILS",
                  "currencyName": "Israeli Shekel",
                  "usdPerUnit": 0.272975856,
                  "unitsPerUsd": 3.6633276465
                },
                {
                  "currencyCode": "PLN",
                  "currencyName": "Polish Zloty",
                  "usdPerUnit": 0.2736517514,
                  "unitsPerUsd": 3.6542795544
                },
                {
                  "currencyCode": "QAR",
                  "currencyName": "Qatari Riyal",
                  "usdPerUnit": 0.2747252747,
                  "unitsPerUsd": 3.64
                },
                {
                  "currencyCode": "XAU",
                  "currencyName": "Gold Ounce",
                  "usdPerUnit": 1223.337661502,
                  "unitsPerUsd": 8.174358E-4
                },
                {
                  "currencyCode": "OMR",
                  "currencyName": "Omani Rial",
                  "usdPerUnit": 2.6007802341,
                  "unitsPerUsd": 0.3845
                },
                {
                  "currencyCode": "COP",
                  "currencyName": "Colombian Peso",
                  "usdPerUnit": 3.473643E-4,
                  "unitsPerUsd": 2878.8217148693
                },
                {
                  "currencyCode": "CLP",
                  "currencyName": "Chilean Peso",
                  "usdPerUnit": 0.0015613905,
                  "unitsPerUsd": 640.4547817112
                },
                {
                  "currencyCode": "TWD",
                  "currencyName": "Taiwan New Dollar",
                  "usdPerUnit": 0.0326849389,
                  "unitsPerUsd": 30.5951314185
                },
                {
                  "currencyCode": "ARS",
                  "currencyName": "Argentine Peso",
                  "usdPerUnit": 0.0365984989,
                  "unitsPerUsd": 27.3235249818
                },
                {
                  "currencyCode": "CZK",
                  "currencyName": "Czech Koruna",
                  "usdPerUnit": 0.045649053,
                  "unitsPerUsd": 21.9062594693
                },
                {
                  "currencyCode": "VND",
                  "currencyName": "Vietnamese Dong",
                  "usdPerUnit": 4.30552E-5,
                  "unitsPerUsd": 23226.0251565508
                },
                {
                  "currencyCode": "MAD",
                  "currencyName": "Moroccan Dirham",
                  "usdPerUnit": 0.1058631072,
                  "unitsPerUsd": 9.4461614271
                },
                {
                  "currencyCode": "JOD",
                  "currencyName": "Jordanian Dinar",
                  "usdPerUnit": 1.4104372355,
                  "unitsPerUsd": 0.709
                },
                {
                  "currencyCode": "BHD",
                  "currencyName": "Bahraini Dinar",
                  "usdPerUnit": 2.6595744681,
                  "unitsPerUsd": 0.376
                },
                {
                  "currencyCode": "XOF",
                  "currencyName": "CFA Franc",
                  "usdPerUnit": 0.0017835648,
                  "unitsPerUsd": 560.6748970189
                },
                {
                  "currencyCode": "LKR",
                  "currencyName": "Sri Lankan Rupee",
                  "usdPerUnit": 0.0062633926,
                  "unitsPerUsd": 159.657882788
                },
                {
                  "currencyCode": "UAH",
                  "currencyName": "Ukrainian Hryvnia",
                  "usdPerUnit": 0.0373929636,
                  "unitsPerUsd": 26.742999338
                },
                {
                  "currencyCode": "NGN",
                  "currencyName": "Nigerian Naira",
                  "usdPerUnit": 0.0027727832,
                  "unitsPerUsd": 360.6484669634
                },
                {
                  "currencyCode": "TND",
                  "currencyName": "Tunisian Dinar",
                  "usdPerUnit": 0.3722977973,
                  "unitsPerUsd": 2.6860218007
                },
                {
                  "currencyCode": "UGX",
                  "currencyName": "Ugandan Shilling",
                  "usdPerUnit": 2.703308E-4,
                  "unitsPerUsd": 3699.1721877494
                },
                {
                  "currencyCode": "RON",
                  "currencyName": "Romanian Leu",
                  "usdPerUnit": 0.2529630206,
                  "unitsPerUsd": 3.9531469759
                },
                {
                  "currencyCode": "BDT",
                  "currencyName": "Bangladeshi Taka",
                  "usdPerUnit": 0.0118672483,
                  "unitsPerUsd": 84.2655328912
                },
                {
                  "currencyCode": "PEN",
                  "currencyName": "Peruvian Sol",
                  "usdPerUnit": 0.3056336099,
                  "unitsPerUsd": 3.2718914662
                },
                {
                  "currencyCode": "GEL",
                  "currencyName": "Georgian Lari",
                  "usdPerUnit": 0.4088757946,
                  "unitsPerUsd": 2.4457304964
                },
                {
                  "currencyCode": "XAF",
                  "currencyName": "Central African CFA Franc BEAC",
                  "usdPerUnit": 0.0017835648,
                  "unitsPerUsd": 560.6748970189
                },
                {
                  "currencyCode": "FJD",
                  "currencyName": "Fijian Dollar",
                  "usdPerUnit": 0.4758785317,
                  "unitsPerUsd": 2.1013765769
                },
                {
                  "currencyCode": "VEF",
                  "currencyName": "Venezuelan Bolívar",
                  "usdPerUnit": 0.1001251564,
                  "unitsPerUsd": 9.9875
                },
                {
                  "currencyCode": "BYN",
                  "currencyName": "Belarusian Ruble",
                  "usdPerUnit": 0.5030323407,
                  "unitsPerUsd": 1.9879437546
                },
                {
                  "currencyCode": "HRK",
                  "currencyName": "Croatian Kuna",
                  "usdPerUnit": 0.15807544,
                  "unitsPerUsd": 6.3260934129
                },
                {
                  "currencyCode": "UZS",
                  "currencyName": "Uzbekistani Som",
                  "usdPerUnit": 1.282751E-4,
                  "unitsPerUsd": 7795.7476529422
                },
                {
                  "currencyCode": "BGN",
                  "currencyName": "Bulgarian Lev",
                  "usdPerUnit": 0.5981817454,
                  "unitsPerUsd": 1.6717327261
                },
                {
                  "currencyCode": "DZD",
                  "currencyName": "Algerian Dinar",
                  "usdPerUnit": 0.0084487371,
                  "unitsPerUsd": 118.3608853371
                },
                {
                  "currencyCode": "IRR",
                  "currencyName": "Iranian Rial",
                  "usdPerUnit": 2.27322E-5,
                  "unitsPerUsd": 43990.5121496107
                },
                {
                  "currencyCode": "DOP",
                  "currencyName": "Dominican Peso",
                  "usdPerUnit": 0.020103182,
                  "unitsPerUsd": 49.743368967
                },
                {
                  "currencyCode": "ISK",
                  "currencyName": "Icelandic Krona",
                  "usdPerUnit": 0.0095242961,
                  "unitsPerUsd": 104.9946358921
                },
                {
                  "currencyCode": "XAG",
                  "currencyName": "Silver Ounce",
                  "usdPerUnit": 15.4934253053,
                  "unitsPerUsd": 0.0645435067
                },
                {
                  "currencyCode": "CRC",
                  "currencyName": "Costa Rican Colon",
                  "usdPerUnit": 0.0017618312,
                  "unitsPerUsd": 567.5912599852
                },
                {
                  "currencyCode": "SYP",
                  "currencyName": "Syrian Pound",
                  "usdPerUnit": 0.0019415326,
                  "unitsPerUsd": 515.0570269046
                },
                {
                  "currencyCode": "LYD",
                  "currencyName": "Libyan Dinar",
                  "usdPerUnit": 0.7276945372,
                  "unitsPerUsd": 1.3742029778
                },
                {
                  "currencyCode": "JMD",
                  "currencyName": "Jamaican Dollar",
                  "usdPerUnit": 0.0075203978,
                  "unitsPerUsd": 132.9716901236
                },
                {
                  "currencyCode": "MUR",
                  "currencyName": "Mauritian Rupee",
                  "usdPerUnit": 0.0289887883,
                  "unitsPerUsd": 34.4960951111
                },
                {
                  "currencyCode": "GHS",
                  "currencyName": "Ghanaian Cedi",
                  "usdPerUnit": 0.2074973158,
                  "unitsPerUsd": 4.819339452
                },
                {
                  "currencyCode": "AOA",
                  "currencyName": "Angolan Kwanza",
                  "usdPerUnit": 0.0039212176,
                  "unitsPerUsd": 255.0228286747
                },
                {
                  "currencyCode": "UYU",
                  "currencyName": "Uruguayan Peso",
                  "usdPerUnit": 0.0325558548,
                  "unitsPerUsd": 30.716441238
                },
                {
                  "currencyCode": "AFN",
                  "currencyName": "Afghan Afghani",
                  "usdPerUnit": 0.013829956,
                  "unitsPerUsd": 72.3068098325
                },
                {
                  "currencyCode": "LBP",
                  "currencyName": "Lebanese Pound",
                  "usdPerUnit": 6.633499E-4,
                  "unitsPerUsd": 1507.5
                },
                {
                  "currencyCode": "XPF",
                  "currencyName": "CFP Franc",
                  "usdPerUnit": 0.0098041123,
                  "unitsPerUsd": 101.9980155607
                },
                {
                  "currencyCode": "TTD",
                  "currencyName": "Trinidadian Dollar",
                  "usdPerUnit": 0.1484748248,
                  "unitsPerUsd": 6.7351485442
                },
                {
                  "currencyCode": "TZS",
                  "currencyName": "Tanzanian Shilling",
                  "usdPerUnit": 4.38733E-4,
                  "unitsPerUsd": 2279.2904710886
                },
                {
                  "currencyCode": "ALL",
                  "currencyName": "Albanian Lek",
                  "usdPerUnit": 0.0092915857,
                  "unitsPerUsd": 107.6242559951
                },
                {
                  "currencyCode": "XCD",
                  "currencyName": "East Caribbean Dollar",
                  "usdPerUnit": 0.3700331062,
                  "unitsPerUsd": 2.7024608968
                },
                {
                  "currencyCode": "GTQ",
                  "currencyName": "Guatemalan Quetzal",
                  "usdPerUnit": 0.1334905514,
                  "unitsPerUsd": 7.4911668984
                },
                {
                  "currencyCode": "NPR",
                  "currencyName": "Nepalese Rupee",
                  "usdPerUnit": 0.0090619782,
                  "unitsPerUsd": 110.3511816843
                },
                {
                  "currencyCode": "BOB",
                  "currencyName": "Bolivian Bolíviano",
                  "usdPerUnit": 0.1448953112,
                  "unitsPerUsd": 6.9015345736
                },
                {
                  "currencyCode": "ZWD",
                  "currencyName": "Zimbabwean Dollar",
                  "usdPerUnit": 0.0027631943,
                  "unitsPerUsd": 361.9
                },
                {
                  "currencyCode": "BBD",
                  "currencyName": "Barbadian or Bajan Dollar",
                  "usdPerUnit": 0.5,
                  "unitsPerUsd": 2.0
                },
                {
                  "currencyCode": "CUC",
                  "currencyName": "Cuban Convertible Peso",
                  "usdPerUnit": 1.0,
                  "unitsPerUsd": 1.0
                },
                {
                  "currencyCode": "LAK",
                  "currencyName": "Lao Kip",
                  "usdPerUnit": 1.188673E-4,
                  "unitsPerUsd": 8412.7402205915
                },
                {
                  "currencyCode": "BND",
                  "currencyName": "Bruneian Dollar",
                  "usdPerUnit": 0.7341930856,
                  "unitsPerUsd": 1.3620395229
                },
                {
                  "currencyCode": "BWP",
                  "currencyName": "Botswana Pula",
                  "usdPerUnit": 0.0977124532,
                  "unitsPerUsd": 10.234110052
                },
                {
                  "currencyCode": "HNL",
                  "currencyName": "Honduran Lempira",
                  "usdPerUnit": 0.0417791634,
                  "unitsPerUsd": 23.9353763798
                },
                {
                  "currencyCode": "PYG",
                  "currencyName": "Paraguayan Guarani",
                  "usdPerUnit": 1.742164E-4,
                  "unitsPerUsd": 5739.9882793568
                },
                {
                  "currencyCode": "ETB",
                  "currencyName": "Ethiopian Birr",
                  "usdPerUnit": 0.0363202607,
                  "unitsPerUsd": 27.5328420405
                },
                {
                  "currencyCode": "NAD",
                  "currencyName": "Namibian Dollar",
                  "usdPerUnit": 0.0760365525,
                  "unitsPerUsd": 13.1515694369
                },
                {
                  "currencyCode": "PGK",
                  "currencyName": "Papua New Guinean Kina",
                  "usdPerUnit": 0.3063179179,
                  "unitsPerUsd": 3.2645821269
                },
                {
                  "currencyCode": "SDG",
                  "currencyName": "Sudanese Pound",
                  "usdPerUnit": 0.0553421674,
                  "unitsPerUsd": 18.0694043497
                },
                {
                  "currencyCode": "MOP",
                  "currencyName": "Macau Pataca",
                  "usdPerUnit": 0.1237066373,
                  "unitsPerUsd": 8.0836406359
                },
                {
                  "currencyCode": "NIO",
                  "currencyName": "Nicaraguan Cordoba",
                  "usdPerUnit": 0.0315622238,
                  "unitsPerUsd": 31.6834456109
                },
                {
                  "currencyCode": "BMD",
                  "currencyName": "Bermudian Dollar",
                  "usdPerUnit": 1.0,
                  "unitsPerUsd": 1.0
                },
                {
                  "currencyCode": "KZT",
                  "currencyName": "Kazakhstani Tenge",
                  "usdPerUnit": 0.002883621,
                  "unitsPerUsd": 346.7862103934
                },
                {
                  "currencyCode": "PAB",
                  "currencyName": "Panamanian Balboa",
                  "usdPerUnit": 1.0,
                  "unitsPerUsd": 1.0
                },
                {
                  "currencyCode": "BAM",
                  "currencyName": "Bosnian Convertible Marka",
                  "usdPerUnit": 0.5981817454,
                  "unitsPerUsd": 1.6717327261
                },
                {
                  "currencyCode": "GYD",
                  "currencyName": "Guyanese Dollar",
                  "usdPerUnit": 0.0047783687,
                  "unitsPerUsd": 209.2764438449
                },
                {
                  "currencyCode": "YER",
                  "currencyName": "Yemeni Rial",
                  "usdPerUnit": 0.0039950758,
                  "unitsPerUsd": 250.3081399306
                },
                {
                  "currencyCode": "MGA",
                  "currencyName": "Malagasy Ariary",
                  "usdPerUnit": 2.984279E-4,
                  "unitsPerUsd": 3350.8935480754
                },
                {
                  "currencyCode": "KYD",
                  "currencyName": "Caymanian Dollar",
                  "usdPerUnit": 1.2194937434,
                  "unitsPerUsd": 0.8200124071
                },
                {
                  "currencyCode": "MZN",
                  "currencyName": "Mozambican Metical",
                  "usdPerUnit": 0.0171221179,
                  "unitsPerUsd": 58.4039899093
                },
                {
                  "currencyCode": "RSD",
                  "currencyName": "Serbian Dinar",
                  "usdPerUnit": 0.009902449,
                  "unitsPerUsd": 100.9851195415
                },
                {
                  "currencyCode": "SCR",
                  "currencyName": "Seychellois Rupee",
                  "usdPerUnit": 0.0735698617,
                  "unitsPerUsd": 13.59252249
                },
                {
                  "currencyCode": "AMD",
                  "currencyName": "Armenian Dram",
                  "usdPerUnit": 0.0020793752,
                  "unitsPerUsd": 480.9136795375
                },
                {
                  "currencyCode": "SBD",
                  "currencyName": "Solomon Islander Dollar",
                  "usdPerUnit": 0.127708941,
                  "unitsPerUsd": 7.8303053202
                },
                {
                  "currencyCode": "AZN",
                  "currencyName": "Azerbaijan Manat",
                  "usdPerUnit": 0.587817636,
                  "unitsPerUsd": 1.7012078897
                },
                {
                  "currencyCode": "SLL",
                  "currencyName": "Sierra Leonean Leone",
                  "usdPerUnit": 1.257602E-4,
                  "unitsPerUsd": 7951.6442776536
                },
                {
                  "currencyCode": "TOP",
                  "currencyName": "Tongan Pa'anga",
                  "usdPerUnit": 0.4422711512,
                  "unitsPerUsd": 2.2610563619
                },
                {
                  "currencyCode": "BZD",
                  "currencyName": "Belizean Dollar",
                  "usdPerUnit": 0.4973631122,
                  "unitsPerUsd": 2.0106034714
                },
                {
                  "currencyCode": "MWK",
                  "currencyName": "Malawian Kwacha",
                  "usdPerUnit": 0.0013768783,
                  "unitsPerUsd": 726.2806066265
                },
                {
                  "currencyCode": "GMD",
                  "currencyName": "Gambian Dalasi",
                  "usdPerUnit": 0.0208019846,
                  "unitsPerUsd": 48.0723362301
                },
                {
                  "currencyCode": "BIF",
                  "currencyName": "Burundian Franc",
                  "usdPerUnit": 5.614921E-4,
                  "unitsPerUsd": 1780.9690950928
                },
                {
                  "currencyCode": "SOS",
                  "currencyName": "Somali Shilling",
                  "usdPerUnit": 0.0017246939,
                  "unitsPerUsd": 579.8130487451
                },
                {
                  "currencyCode": "HTG",
                  "currencyName": "Haitian Gourde",
                  "usdPerUnit": 0.0148762846,
                  "unitsPerUsd": 67.2210854047
                },
                {
                  "currencyCode": "GNF",
                  "currencyName": "Guinean Franc",
                  "usdPerUnit": 1.099736E-4,
                  "unitsPerUsd": 9093.0892320635
                },
                {
                  "currencyCode": "MVR",
                  "currencyName": "Maldivian Rufiyaa",
                  "usdPerUnit": 0.0647537572,
                  "unitsPerUsd": 15.4431193455
                },
                {
                  "currencyCode": "MNT",
                  "currencyName": "Mongolian Tughrik",
                  "usdPerUnit": 4.062166E-4,
                  "unitsPerUsd": 2461.7407320546
                },
                {
                  "currencyCode": "CDF",
                  "currencyName": "Congolese Franc",
                  "usdPerUnit": 6.207688E-4,
                  "unitsPerUsd": 1610.9057432653
                },
                {
                  "currencyCode": "STD",
                  "currencyName": "Sao Tomean Dobra",
                  "usdPerUnit": 4.7678E-5,
                  "unitsPerUsd": 20974.0315615391
                },
                {
                  "currencyCode": "TJS",
                  "currencyName": "Tajikistani Somoni",
                  "usdPerUnit": 0.1061570604,
                  "unitsPerUsd": 9.420004623
                },
                {
                  "currencyCode": "KPW",
                  "currencyName": "North Korean Won",
                  "usdPerUnit": 0.0011110753,
                  "unitsPerUsd": 900.0290019946
                },
                {
                  "currencyCode": "MMK",
                  "currencyName": "Burmese Kyat",
                  "usdPerUnit": 6.891339E-4,
                  "unitsPerUsd": 1451.0968465078
                },
                {
                  "currencyCode": "LSL",
                  "currencyName": "Basotho Loti",
                  "usdPerUnit": 0.0760365525,
                  "unitsPerUsd": 13.1515694369
                },
                {
                  "currencyCode": "LRD",
                  "currencyName": "Liberian Dollar",
                  "usdPerUnit": 0.0064877349,
                  "unitsPerUsd": 154.1370019153
                },
                {
                  "currencyCode": "KGS",
                  "currencyName": "Kyrgyzstani Som",
                  "usdPerUnit": 0.0146908843,
                  "unitsPerUsd": 68.0694218455
                },
                {
                  "currencyCode": "GIP",
                  "currencyName": "Gibraltar Pound",
                  "usdPerUnit": 1.3130287506,
                  "unitsPerUsd": 0.7615979464
                },
                {
                  "currencyCode": "XPT",
                  "currencyName": "Platinum Ounce",
                  "usdPerUnit": 829.1631264856,
                  "unitsPerUsd": 0.0012060353
                },
                {
                  "currencyCode": "MDL",
                  "currencyName": "Moldovan Leu",
                  "usdPerUnit": 0.0602127757,
                  "unitsPerUsd": 16.6077711646
                },
                {
                  "currencyCode": "CUP",
                  "currencyName": "Cuban Peso",
                  "usdPerUnit": 0.0377358491,
                  "unitsPerUsd": 26.5
                },
                {
                  "currencyCode": "KHR",
                  "currencyName": "Cambodian Riel",
                  "usdPerUnit": 2.462579E-4,
                  "unitsPerUsd": 4060.7828870671
                },
                {
                  "currencyCode": "MKD",
                  "currencyName": "Macedonian Denar",
                  "usdPerUnit": 0.0190234532,
                  "unitsPerUsd": 52.5666918336
                },
                {
                  "currencyCode": "VUV",
                  "currencyName": "Ni-Vanuatu Vatu",
                  "usdPerUnit": 0.0089591967,
                  "unitsPerUsd": 111.6171495011
                },
                {
                  "currencyCode": "MRO",
                  "currencyName": "Mauritanian Ouguiya",
                  "usdPerUnit": 0.0028101809,
                  "unitsPerUsd": 355.8489712957
                },
                {
                  "currencyCode": "ANG",
                  "currencyName": "Dutch Guilder",
                  "usdPerUnit": 0.5581310657,
                  "unitsPerUsd": 1.7916938537
                },
                {
                  "currencyCode": "SZL",
                  "currencyName": "Swazi Lilangeni",
                  "usdPerUnit": 0.0760365525,
                  "unitsPerUsd": 13.1515694369
                },
                {
                  "currencyCode": "CVE",
                  "currencyName": "Cape Verdean Escudo",
                  "usdPerUnit": 0.0106097924,
                  "unitsPerUsd": 94.2525514543
                },
                {
                  "currencyCode": "SRD",
                  "currencyName": "Surinamese Dollar",
                  "usdPerUnit": 0.1341121732,
                  "unitsPerUsd": 7.456444677
                },
                {
                  "currencyCode": "XPD",
                  "currencyName": "Palladium Ounce",
                  "usdPerUnit": 930.7963176581,
                  "unitsPerUsd": 0.0010743489
                },
                {
                  "currencyCode": "SVC",
                  "currencyName": "Salvadoran Colon",
                  "usdPerUnit": 0.1142857143,
                  "unitsPerUsd": 8.75
                },
                {
                  "currencyCode": "BSD",
                  "currencyName": "Bahamian Dollar",
                  "usdPerUnit": 1.0,
                  "unitsPerUsd": 1.0
                },
                {
                  "currencyCode": "XDR",
                  "currencyName": "IMF Special Drawing Rights",
                  "usdPerUnit": 1.4035209953,
                  "unitsPerUsd": 0.7124937948
                },
                {
                  "currencyCode": "RWF",
                  "currencyName": "Rwandan Franc",
                  "usdPerUnit": 0.0011422033,
                  "unitsPerUsd": 875.5009085237
                },
                {
                  "currencyCode": "AWG",
                  "currencyName": "Aruban or Dutch Guilder",
                  "usdPerUnit": 0.5586592179,
                  "unitsPerUsd": 1.79
                },
                {
                  "currencyCode": "DJF",
                  "currencyName": "Djiboutian Franc",
                  "usdPerUnit": 0.0056179722,
                  "unitsPerUsd": 178.0001694192
                },
                {
                  "currencyCode": "BTN",
                  "currencyName": "Bhutanese Ngultrum",
                  "usdPerUnit": 0.0145671299,
                  "unitsPerUsd": 68.6477024474
                },
                {
                  "currencyCode": "KMF",
                  "currencyName": "Comorian Franc",
                  "usdPerUnit": 0.0023780864,
                  "unitsPerUsd": 420.5061727642
                },
                {
                  "currencyCode": "WST",
                  "currencyName": "Samoan Tala",
                  "usdPerUnit": 0.3876308694,
                  "unitsPerUsd": 2.5797739008
                },
                {
                  "currencyCode": "SPL",
                  "currencyName": "Seborgan Luigino",
                  "usdPerUnit": 6.000000024,
                  "unitsPerUsd": 0.166666666
                },
                {
                  "currencyCode": "ERN",
                  "currencyName": "Eritrean Nakfa",
                  "usdPerUnit": 0.0666666667,
                  "unitsPerUsd": 15.0
                },
                {
                  "currencyCode": "FKP",
                  "currencyName": "Falkland Island Pound",
                  "usdPerUnit": 1.3130287506,
                  "unitsPerUsd": 0.7615979464
                },
                {
                  "currencyCode": "SHP",
                  "currencyName": "Saint Helenian Pound",
                  "usdPerUnit": 1.3130287506,
                  "unitsPerUsd": 0.7615979464
                },
                {
                  "currencyCode": "JEP",
                  "currencyName": "Jersey Pound",
                  "usdPerUnit": 1.3130287506,
                  "unitsPerUsd": 0.7615979464
                },
                {
                  "currencyCode": "TMT",
                  "currencyName": "Turkmenistani Manat",
                  "usdPerUnit": 0.2857143471,
                  "unitsPerUsd": 3.4999992479
                },
                {
                  "currencyCode": "TVD",
                  "currencyName": "Tuvaluan Dollar",
                  "usdPerUnit": 0.7400585461,
                  "unitsPerUsd": 1.3512444459
                },
                {
                  "currencyCode": "IMP",
                  "currencyName": "Isle of Man Pound",
                  "usdPerUnit": 1.3130287506,
                  "unitsPerUsd": 0.7615979464
                },
                {
                  "currencyCode": "GGP",
                  "currencyName": "Guernsey Pound",
                  "usdPerUnit": 1.3130287506,
                  "unitsPerUsd": 0.7615979464
                },
                {
                  "currencyCode": "ZMW",
                  "currencyName": "Zambian Kwacha",
                  "usdPerUnit": 0.0997095058,
                  "unitsPerUsd": 10.0291340528
                }
              ]
            }
        """
    }
}