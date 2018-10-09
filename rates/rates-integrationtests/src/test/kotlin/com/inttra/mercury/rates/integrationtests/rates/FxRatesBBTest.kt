package com.inttra.mercury.rates.integrationtests.rates

import com.inttra.mercury.rates.integrationtests.functions.FxRatesFunctions
import com.inttra.mercury.rates.integrationtests.utils.shouldBe
import com.inttra.mercury.rates.integrationtests.utils.toJson
import com.inttra.mercury.rates.integrationtests.rules.RatesAPIBBRule
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.data.Offset
import org.junit.Rule
import org.junit.Test

class FxRatesBBTest {
    @get:Rule
    val bbRule = RatesAPIBBRule()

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
            "fxRates": [{
                "currencyCode": "AED",
                "usdPerUnit": 0.2722584931036924,
                "unitsPerUsd": 3.67298,
                "currencyName": "Emirati Dirham"
            },
            {
                "currencyCode": "AFN",
                "usdPerUnit": 0.013197400634692031,
                "unitsPerUsd": 75.772497,
                "currencyName": "Afghan Afghani"
            },
            {
                "currencyCode": "ALL",
                "usdPerUnit": 0.009192443388682107,
                "unitsPerUsd": 108.785005,
                "currencyName": "Albanian Lek"
            },
            {
                "currencyCode": "AMD",
                "usdPerUnit": 0.002074753535877966,
                "unitsPerUsd": 481.98496,
                "currencyName": "Armenian Dram"
            },
            {
                "currencyCode": "ANG",
                "usdPerUnit": 0.5646045989303001,
                "unitsPerUsd": 1.771151,
                "currencyName": "Dutch Guilder"
            },
            {
                "currencyCode": "AOA",
                "usdPerUnit": 0.0033959546810527004,
                "unitsPerUsd": 294.468005,
                "currencyName": "Angolan Kwanza"
            },
            {
                "currencyCode": "ARS",
                "usdPerUnit": 0.024219095822198704,
                "unitsPerUsd": 41.289733,
                "currencyName": "Argentine Peso"
            },
            {
                "currencyCode": "AUD",
                "usdPerUnit": 0.7213185703465936,
                "unitsPerUsd": 1.38635,
                "currencyName": "Australian Dollar"
            },
            {
                "currencyCode": "AWG",
                "usdPerUnit": 0.5554012774229381,
                "unitsPerUsd": 1.8005,
                "currencyName": "Aruban or Dutch Guilder"
            },
            {
                "currencyCode": "AZN",
                "usdPerUnit": 0.5873725474993495,
                "unitsPerUsd": 1.702497,
                "currencyName": "Azerbaijan Manat"
            },
            {
                "currencyCode": "BAM",
                "usdPerUnit": 0.5933665183448159,
                "unitsPerUsd": 1.685299,
                "currencyName": "Bosnian Convertible Marka"
            },
            {
                "currencyCode": "BBD",
                "usdPerUnit": 0.5006633789771447,
                "unitsPerUsd": 1.99735,
                "currencyName": "Barbadian or Bajan Dollar"
            },
            {
                "currencyCode": "BDT",
                "usdPerUnit": 0.0119595699085118,
                "unitsPerUsd": 83.615047,
                "currencyName": "Bangladeshi Taka"
            },
            {
                "currencyCode": "BGN",
                "usdPerUnit": 0.5928374564190365,
                "unitsPerUsd": 1.686803,
                "currencyName": "Bulgarian Lev"
            },
            {
                "currencyCode": "BHD",
                "usdPerUnit": 2.6528013582342953,
                "unitsPerUsd": 0.37696,
                "currencyName": "Bahraini Dinar"
            },
            {
                "currencyCode": "BIF",
                "usdPerUnit": 5.653071030837502E-4,
                "unitsPerUsd": 1768.95,
                "currencyName": "Burundian Franc"
            },
            {
                "currencyCode": "BMD",
                "usdPerUnit": 1.0,
                "unitsPerUsd": 1.0,
                "currencyName": "Bermudian Dollar"
            },
            {
                "currencyCode": "BND",
                "usdPerUnit": 0.7324129344124217,
                "unitsPerUsd": 1.36535,
                "currencyName": "Bruneian Dollar"
            },
            {
                "currencyCode": "BOB",
                "usdPerUnit": 0.14502203174706302,
                "unitsPerUsd": 6.895504,
                "currencyName": "Bolivian Bolíviano"
            },
            {
                "currencyCode": "BRL",
                "usdPerUnit": 0.2469654124939802,
                "unitsPerUsd": 4.04915,
                "currencyName": "Brazilian Real"
            },
            {
                "currencyCode": "BSD",
                "usdPerUnit": 1.0021245039483706,
                "unitsPerUsd": 0.99788,
                "currencyName": "Bahamian Dollar"
            },
            {
                "currencyCode": "BTN",
                "usdPerUnit": 0.013737495204583861,
                "unitsPerUsd": 72.793474,
                "currencyName": "Bhutanese Ngultrum"
            },
            {
                "currencyCode": "BWP",
                "usdPerUnit": 0.09419716276261816,
                "unitsPerUsd": 10.616031,
                "currencyName": "Botswana Pula"
            },
            {
                "currencyCode": "BYN",
                "usdPerUnit": 0.47350749254580826,
                "unitsPerUsd": 2.111899,
                "currencyName": "Belarusian Ruble"
            },
            {
                "currencyCode": "BZD",
                "usdPerUnit": 0.4985790497083312,
                "unitsPerUsd": 2.0057,
                "currencyName": "Belizean Dollar"
            },
            {
                "currencyCode": "CAD",
                "usdPerUnit": 0.7805395870165044,
                "unitsPerUsd": 1.281165,
                "currencyName": "Canadian Dollar"
            },
            {
                "currencyCode": "CDF",
                "usdPerUnit": 6.150062226821616E-4,
                "unitsPerUsd": 1625.999808,
                "currencyName": "Congolese Franc"
            },
            {
                "currencyCode": "CHF",
                "usdPerUnit": 1.016162057524934,
                "unitsPerUsd": 0.984095,
                "currencyName": "Swiss Franc"
            },
            {
                "currencyCode": "CLP",
                "usdPerUnit": 0.0015172184701485315,
                "unitsPerUsd": 659.100861,
                "currencyName": "Chilean Peso"
            },
            {
                "currencyCode": "CNY",
                "usdPerUnit": 0.14558365433315915,
                "unitsPerUsd": 6.868903,
                "currencyName": "Chinese Yuan Renminbi"
            },
            {
                "currencyCode": "COP",
                "usdPerUnit": 3.3559862404564144E-4,
                "unitsPerUsd": 2979.75,
                "currencyName": "Colombian Peso"
            },
            {
                "currencyCode": "CRC",
                "usdPerUnit": 0.0017305379317284165,
                "unitsPerUsd": 577.855002,
                "currencyName": "Costa Rican Colon"
            },
            {
                "currencyCode": "CUC",
                "usdPerUnit": 1.0,
                "unitsPerUsd": 1.0,
                "currencyName": "Cuban Convertible Peso"
            },
            {
                "currencyCode": "CUP",
                "usdPerUnit": 0.03773584905660377,
                "unitsPerUsd": 26.5,
                "currencyName": "Cuban Peso"
            },
            {
                "currencyCode": "CVE",
                "usdPerUnit": 0.01052407626604427,
                "unitsPerUsd": 95.020216,
                "currencyName": "Cape Verdean Escudo"
            },
            {
                "currencyCode": "CZK",
                "usdPerUnit": 0.04505590311178595,
                "unitsPerUsd": 22.19465,
                "currencyName": "Czech Koruna"
            },
            {
                "currencyCode": "DJF",
                "usdPerUnit": 0.005626817542951876,
                "unitsPerUsd": 177.720353,
                "currencyName": "Djiboutian Franc"
            },
            {
                "currencyCode": "DKK",
                "usdPerUnit": 0.15561586534870403,
                "unitsPerUsd": 6.42608,
                "currencyName": "Danish Krone"
            },
            {
                "currencyCode": "DOP",
                "usdPerUnit": 0.01995908308131997,
                "unitsPerUsd": 50.102502,
                "currencyName": "Dominican Peso"
            },
            {
                "currencyCode": "DZD",
                "usdPerUnit": 0.008455900912400165,
                "unitsPerUsd": 118.26061,
                "currencyName": "Algerian Dinar"
            },
            {
                "currencyCode": "EGP",
                "usdPerUnit": 0.05583940898676098,
                "unitsPerUsd": 17.908499,
                "currencyName": "Egyptian Pound"
            },
            {
                "currencyCode": "ERN",
                "usdPerUnit": 0.06666782668685102,
                "unitsPerUsd": 14.999739,
                "currencyName": "Eritrean Nakfa"
            },
            {
                "currencyCode": "ETB",
                "usdPerUnit": 0.036332583235041585,
                "unitsPerUsd": 27.523504,
                "currencyName": "Ethiopian Birr"
            },
            {
                "currencyCode": "EUR",
                "usdPerUnit": 1.1699418031543471,
                "unitsPerUsd": 0.8547433704,
                "currencyName": "Euro"
            },
            {
                "currencyCode": "FJD",
                "usdPerUnit": 0.4719879850738519,
                "unitsPerUsd": 2.118698,
                "currencyName": "Fijian Dollar"
            },
            {
                "currencyCode": "FKP",
                "usdPerUnit": 1.3157721608926198,
                "unitsPerUsd": 0.76001,
                "currencyName": "Falkland Island Pound"
            },
            {
                "currencyCode": "GBP",
                "usdPerUnit": 1.3050996769878298,
                "unitsPerUsd": 0.766225,
                "currencyName": "British Pound"
            },
            {
                "currencyCode": "GEL",
                "usdPerUnit": 0.3831717115054204,
                "unitsPerUsd": 2.609796,
                "currencyName": "Georgian Lari"
            },
            {
                "currencyCode": "GGP",
                "usdPerUnit": 1.3049123425133917,
                "unitsPerUsd": 0.766335,
                "currencyName": "Guernsey Pound"
            },
            {
                "currencyCode": "GHS",
                "usdPerUnit": 0.20990764063811923,
                "unitsPerUsd": 4.764,
                "currencyName": "Ghanaian Cedi"
            },
            {
                "currencyCode": "GIP",
                "usdPerUnit": 1.3157721608926198,
                "unitsPerUsd": 0.76001,
                "currencyName": "Gibraltar Pound"
            },
            {
                "currencyCode": "GMD",
                "usdPerUnit": 0.020286040062129647,
                "unitsPerUsd": 49.294983,
                "currencyName": "Gambian Dalasi"
            },
            {
                "currencyCode": "GNF",
                "usdPerUnit": 1.1074994587774738E-4,
                "unitsPerUsd": 9029.349785,
                "currencyName": "Guinean Franc"
            },
            {
                "currencyCode": "GTQ",
                "usdPerUnit": 0.1302286306863192,
                "unitsPerUsd": 7.678803,
                "currencyName": "Guatemalan Quetzal"
            },
            {
                "currencyCode": "GYD",
                "usdPerUnit": 0.004809769665710042,
                "unitsPerUsd": 207.910164,
                "currencyName": "Guyanese Dollar"
            },
            {
                "currencyCode": "HKD",
                "usdPerUnit": 0.1277427975417176,
                "unitsPerUsd": 7.82823,
                "currencyName": "Hong Kong Dollar"
            },
            {
                "currencyCode": "HNL",
                "usdPerUnit": 0.04168490033682233,
                "unitsPerUsd": 23.989502,
                "currencyName": "Honduran Lempira"
            },
            {
                "currencyCode": "HRK",
                "usdPerUnit": 0.15613041386113324,
                "unitsPerUsd": 6.404902,
                "currencyName": "Croatian Kuna"
            },
            {
                "currencyCode": "HTG",
                "usdPerUnit": 0.014353689669038078,
                "unitsPerUsd": 69.668498,
                "currencyName": "Haitian Gourde"
            },
            {
                "currencyCode": "HUF",
                "usdPerUnit": 0.0035859777669163292,
                "unitsPerUsd": 278.863971,
                "currencyName": "Hungarian Forint"
            },
            {
                "currencyCode": "IDR",
                "usdPerUnit": 6.70360352207329E-5,
                "unitsPerUsd": 14917.35,
                "currencyName": "Indonesian Rupiah"
            },
            {
                "currencyCode": "ILS",
                "usdPerUnit": 0.27527317421626285,
                "unitsPerUsd": 3.632755,
                "currencyName": "Israeli Shekel"
            },
            {
                "currencyCode": "IMP",
                "usdPerUnit": 1.3049123425133917,
                "unitsPerUsd": 0.766335,
                "currencyName": "Isle of Man Pound"
            },
            {
                "currencyCode": "INR",
                "usdPerUnit": 0.013737214774209642,
                "unitsPerUsd": 72.79496,
                "currencyName": "Indian Rupee"
            },
            {
                "currencyCode": "IQD",
                "usdPerUnit": 8.398773779028262E-4,
                "unitsPerUsd": 1190.65,
                "currencyName": "Iraqi Dinar"
            },
            {
                "currencyCode": "IRR",
                "usdPerUnit": 2.3750148455349828E-5,
                "unitsPerUsd": 42104.99997,
                "currencyName": "Iranian Rial"
            },
            {
                "currencyCode": "ISK",
                "usdPerUnit": 0.009015497730754144,
                "unitsPerUsd": 110.92011,
                "currencyName": "Icelandic Krona"
            },
            {
                "currencyCode": "JEP",
                "usdPerUnit": 1.3049123425133917,
                "unitsPerUsd": 0.766335,
                "currencyName": "Jersey Pound"
            },
            {
                "currencyCode": "JMD",
                "usdPerUnit": 0.0074487935110937745,
                "unitsPerUsd": 134.249929,
                "currencyName": "Jamaican Dollar"
            },
            {
                "currencyCode": "JOD",
                "usdPerUnit": 1.4080699303850226,
                "unitsPerUsd": 0.710192,
                "currencyName": "Jordanian Dinar"
            },
            {
                "currencyCode": "JPY",
                "usdPerUnit": 0.008774123278415013,
                "unitsPerUsd": 113.971501,
                "currencyName": "Japanese Yen"
            },
            {
                "currencyCode": "KES",
                "usdPerUnit": 0.009909224664706272,
                "unitsPerUsd": 100.916069,
                "currencyName": "Kenyan Shilling"
            },
            {
                "currencyCode": "KGS",
                "usdPerUnit": 0.014434743110217722,
                "unitsPerUsd": 69.277298,
                "currencyName": "Kyrgyzstani Som"
            },
            {
                "currencyCode": "KHR",
                "usdPerUnit": 2.454953309284745E-4,
                "unitsPerUsd": 4073.397226,
                "currencyName": "Cambodian Riel"
            },
            {
                "currencyCode": "KMF",
                "usdPerUnit": 0.0023601463590009137,
                "unitsPerUsd": 423.702537,
                "currencyName": "Comorian Franc"
            },
            {
                "currencyCode": "KPW",
                "usdPerUnit": 0.001111097273011852,
                "unitsPerUsd": 900.011209,
                "currencyName": "North Korean Won"
            },
            {
                "currencyCode": "KRW",
                "usdPerUnit": 9.003008779425359E-4,
                "unitsPerUsd": 1110.739781,
                "currencyName": "South Korean Won"
            },
            {
                "currencyCode": "KWD",
                "usdPerUnit": 3.2963048422718138,
                "unitsPerUsd": 0.30337,
                "currencyName": "Kuwaiti Dinar"
            },
            {
                "currencyCode": "KYD",
                "usdPerUnit": 1.2026385890644073,
                "unitsPerUsd": 0.831505,
                "currencyName": "Caymanian Dollar"
            },
            {
                "currencyCode": "KZT",
                "usdPerUnit": 0.002759419962307924,
                "unitsPerUsd": 362.395001,
                "currencyName": "Kazakhstani Tenge"
            },
            {
                "currencyCode": "LAK",
                "usdPerUnit": 1.1754058007041923E-4,
                "unitsPerUsd": 8507.700059,
                "currencyName": "Lao Kip"
            },
            {
                "currencyCode": "LBP",
                "usdPerUnit": 6.623614229537209E-4,
                "unitsPerUsd": 1509.749761,
                "currencyName": "Lebanese Pound"
            },
            {
                "currencyCode": "LKR",
                "usdPerUnit": 0.005922942412599122,
                "unitsPerUsd": 168.835003,
                "currencyName": "Sri Lankan Rupee"
            },
            {
                "currencyCode": "LRD",
                "usdPerUnit": 0.006430897323360856,
                "unitsPerUsd": 155.499295,
                "currencyName": "Liberian Dollar"
            },
            {
                "currencyCode": "LSL",
                "usdPerUnit": 0.07054667749134885,
                "unitsPerUsd": 14.175012,
                "currencyName": "Basotho Loti"
            },
            {
                "currencyCode": "LYD",
                "usdPerUnit": 0.7267705948617319,
                "unitsPerUsd": 1.37595,
                "currencyName": "Libyan Dinar"
            },
            {
                "currencyCode": "MAD",
                "usdPerUnit": 0.10605692138604943,
                "unitsPerUsd": 9.428899,
                "currencyName": "Moroccan Dirham"
            },
            {
                "currencyCode": "MDL",
                "usdPerUnit": 0.05929968143618136,
                "unitsPerUsd": 16.863497,
                "currencyName": "Moldovan Leu"
            },
            {
                "currencyCode": "MGA",
                "usdPerUnit": 2.911113511802918E-4,
                "unitsPerUsd": 3435.111671,
                "currencyName": "Malagasy Ariary"
            },
            {
                "currencyCode": "MKD",
                "usdPerUnit": 0.01883026683693245,
                "unitsPerUsd": 53.105992,
                "currencyName": "Macedonian Denar"
            },
            {
                "currencyCode": "MMK",
                "usdPerUnit": 6.419928299736976E-4,
                "unitsPerUsd": 1557.649795,
                "currencyName": "Burmese Kyat"
            },
            {
                "currencyCode": "MNT",
                "usdPerUnit": 3.923487405119898E-4,
                "unitsPerUsd": 2548.752925,
                "currencyName": "Mongolian Tughrik"
            },
            {
                "currencyCode": "MOP",
                "usdPerUnit": 0.12432166988866995,
                "unitsPerUsd": 8.04365,
                "currencyName": "Macau Pataca"
            },
            {
                "currencyCode": "MRO",
                "usdPerUnit": 0.002797269853433969,
                "unitsPerUsd": 357.49143,
                "currencyName": "Mauritanian Ouguiya"
            },
            {
                "currencyCode": "MUR",
                "usdPerUnit": 0.029067289962378787,
                "unitsPerUsd": 34.402932,
                "currencyName": "Mauritian Rupee"
            },
            {
                "currencyCode": "MVR",
                "usdPerUnit": 0.06492824325340364,
                "unitsPerUsd": 15.401618,
                "currencyName": "Maldivian Rufiyaa"
            },
            {
                "currencyCode": "MWK",
                "usdPerUnit": 0.0013779134105103002,
                "unitsPerUsd": 725.735008,
                "currencyName": "Malawian Kwacha"
            },
            {
                "currencyCode": "MXN",
                "usdPerUnit": 0.05397120679294562,
                "unitsPerUsd": 18.528398,
                "currencyName": "Mexican Peso"
            },
            {
                "currencyCode": "MYR",
                "usdPerUnit": 0.24139977105645713,
                "unitsPerUsd": 4.142506,
                "currencyName": "Malaysian Ringgit"
            },
            {
                "currencyCode": "MZN",
                "usdPerUnit": 0.01648527859675726,
                "unitsPerUsd": 60.660182,
                "currencyName": "Mozambican Metical"
            },
            {
                "currencyCode": "NAD",
                "usdPerUnit": 0.07049701878682103,
                "unitsPerUsd": 14.184997,
                "currencyName": "Namibian Dollar"
            },
            {
                "currencyCode": "NGN",
                "usdPerUnit": 0.002748383208609871,
                "unitsPerUsd": 363.85028,
                "currencyName": "Nigerian Naira"
            },
            {
                "currencyCode": "NIO",
                "usdPerUnit": 0.03121686719757817,
                "unitsPerUsd": 32.033964,
                "currencyName": "Nicaraguan Cordoba"
            },
            {
                "currencyCode": "NOK",
                "usdPerUnit": 0.12277139230125153,
                "unitsPerUsd": 8.14522,
                "currencyName": "Norwegian Krone"
            },
            {
                "currencyCode": "NPR",
                "usdPerUnit": 0.00864083628640394,
                "unitsPerUsd": 115.729539,
                "currencyName": "Nepalese Rupee"
            },
            {
                "currencyCode": "NZD",
                "usdPerUnit": 0.6610215426920764,
                "unitsPerUsd": 1.51281,
                "currencyName": "New Zealand Dollar"
            },
            {
                "currencyCode": "OMR",
                "usdPerUnit": 2.597470064157511,
                "unitsPerUsd": 0.38499,
                "currencyName": "Omani Rial"
            },
            {
                "currencyCode": "PAB",
                "usdPerUnit": 1.0021496109154135,
                "unitsPerUsd": 0.997855,
                "currencyName": "Panamanian Balboa"
            },
            {
                "currencyCode": "PEN",
                "usdPerUnit": 0.3037436403675298,
                "unitsPerUsd": 3.29225,
                "currencyName": "Peruvian Sol"
            },
            {
                "currencyCode": "PGK",
                "usdPerUnit": 0.30043111865527033,
                "unitsPerUsd": 3.32855,
                "currencyName": "Papua New Guinean Kina"
            },
            {
                "currencyCode": "PHP",
                "usdPerUnit": 0.018472168085941834,
                "unitsPerUsd": 54.135497,
                "currencyName": "Philippine Piso"
            },
            {
                "currencyCode": "PKR",
                "usdPerUnit": 0.008132713126124165,
                "unitsPerUsd": 122.960196,
                "currencyName": "Pakistani Rupee"
            },
            {
                "currencyCode": "PLN",
                "usdPerUnit": 0.27108374129177365,
                "unitsPerUsd": 3.688897,
                "currencyName": "Polish Zloty"
            },
            {
                "currencyCode": "PYG",
                "usdPerUnit": 1.6991343436231407E-4,
                "unitsPerUsd": 5885.349818,
                "currencyName": "Paraguayan Guarani"
            },
            {
                "currencyCode": "QAR",
                "usdPerUnit": 0.2746468042097862,
                "unitsPerUsd": 3.64104,
                "currencyName": "Qatari Riyal"
            },
            {
                "currencyCode": "RON",
                "usdPerUnit": 0.24903064820187418,
                "unitsPerUsd": 4.01557,
                "currencyName": "Romanian Leu"
            },
            {
                "currencyCode": "RSD",
                "usdPerUnit": 0.00980439871603163,
                "unitsPerUsd": 101.995036,
                "currencyName": "Serbian Dinar"
            },
            {
                "currencyCode": "RUB",
                "usdPerUnit": 0.015234154438007777,
                "unitsPerUsd": 65.641976,
                "currencyName": "Russian Ruble"
            },
            {
                "currencyCode": "RWF",
                "usdPerUnit": 0.0011326760036925237,
                "unitsPerUsd": 882.865,
                "currencyName": "Rwandan Franc"
            },
            {
                "currencyCode": "SAR",
                "usdPerUnit": 0.26664512174083,
                "unitsPerUsd": 3.750303,
                "currencyName": "Saudi Arabian Riyal"
            },
            {
                "currencyCode": "SBD",
                "usdPerUnit": 0.11304352741022931,
                "unitsPerUsd": 8.84615,
                "currencyName": "Solomon Islander Dollar"
            },
            {
                "currencyCode": "SCR",
                "usdPerUnit": 0.07350247526935717,
                "unitsPerUsd": 13.604984,
                "currencyName": "Seychellois Rupee"
            },
            {
                "currencyCode": "SDG",
                "usdPerUnit": 0.05548618241470873,
                "unitsPerUsd": 18.022505,
                "currencyName": "Sudanese Pound"
            },
            {
                "currencyCode": "SEK",
                "usdPerUnit": 0.11242233022260745,
                "unitsPerUsd": 8.89503,
                "currencyName": "Swedish Krona"
            },
            {
                "currencyCode": "SGD",
                "usdPerUnit": 0.7295547746077002,
                "unitsPerUsd": 1.370699,
                "currencyName": "Singapore Dollar"
            },
            {
                "currencyCode": "SHP",
                "usdPerUnit": 0.7570595805889924,
                "unitsPerUsd": 1.3209,
                "currencyName": "Saint Helenian Pound"
            },
            {
                "currencyCode": "SLL",
                "usdPerUnit": 1.1834319350162811E-4,
                "unitsPerUsd": 8450.000126,
                "currencyName": "Sierra Leonean Leone"
            },
            {
                "currencyCode": "SOS",
                "usdPerUnit": 0.0017315625098368983,
                "unitsPerUsd": 577.513081,
                "currencyName": "Somali Shilling"
            },
            {
                "currencyCode": "SRD",
                "usdPerUnit": 0.1340839172240982,
                "unitsPerUsd": 7.458016,
                "currencyName": "Surinamese Dollar"
            },
            {
                "currencyCode": "STD",
                "usdPerUnit": 4.755538608196119E-5,
                "unitsPerUsd": 21028.112321,
                "currencyName": "Sao Tomean Dobra"
            },
            {
                "currencyCode": "SVC",
                "usdPerUnit": 0.11453176779096395,
                "unitsPerUsd": 8.731202,
                "currencyName": "Salvadoran Colon"
            },
            {
                "currencyCode": "SYP",
                "usdPerUnit": 0.001941747203318008,
                "unitsPerUsd": 515.000098,
                "currencyName": "Syrian Pound"
            },
            {
                "currencyCode": "SZL",
                "usdPerUnit": 0.07038761403233396,
                "unitsPerUsd": 14.207045,
                "currencyName": "Swazi Lilangeni"
            },
            {
                "currencyCode": "THB",
                "usdPerUnit": 0.031024584097611035,
                "unitsPerUsd": 32.232503,
                "currencyName": "Thai Baht"
            },
            {
                "currencyCode": "TJS",
                "usdPerUnit": 0.10632530290218105,
                "unitsPerUsd": 9.405099,
                "currencyName": "Tajikistani Somoni"
            },
            {
                "currencyCode": "TMT",
                "usdPerUnit": 0.2857142857142857,
                "unitsPerUsd": 3.5,
                "currencyName": "Turkmenistani Manat"
            },
            {
                "currencyCode": "TND",
                "usdPerUnit": 0.3565827674959118,
                "unitsPerUsd": 2.804398,
                "currencyName": "Tunisian Dinar"
            },
            {
                "currencyCode": "TOP",
                "usdPerUnit": 0.43883708173340646,
                "unitsPerUsd": 2.27875,
                "currencyName": "Tongan Pa'anga"
            },
            {
                "currencyCode": "TRY",
                "usdPerUnit": 0.16711690746820393,
                "unitsPerUsd": 5.983835,
                "currencyName": "Turkish Lira"
            },
            {
                "currencyCode": "TTD",
                "usdPerUnit": 0.1486867245058025,
                "unitsPerUsd": 6.72555,
                "currencyName": "Trinidadian Dollar"
            },
            {
                "currencyCode": "TWD",
                "usdPerUnit": 0.032777752611747715,
                "unitsPerUsd": 30.508498,
                "currencyName": "Taiwan New Dollar"
            },
            {
                "currencyCode": "TZS",
                "usdPerUnit": 4.378674382944147E-4,
                "unitsPerUsd": 2283.796219,
                "currencyName": "Tanzanian Shilling"
            },
            {
                "currencyCode": "UAH",
                "usdPerUnit": 0.035456592266917226,
                "unitsPerUsd": 28.2035,
                "currencyName": "Ukrainian Hryvnia"
            },
            {
                "currencyCode": "UGX",
                "usdPerUnit": 2.619858305256984E-4,
                "unitsPerUsd": 3817.000324,
                "currencyName": "Ugandan Shilling"
            },
            {
                "currencyCode": "USD",
                "usdPerUnit": 1.0,
                "unitsPerUsd": 1.0,
                "currencyName": "US Dollar"
            },
            {
                "currencyCode": "UYU",
                "usdPerUnit": 0.030408079159041458,
                "unitsPerUsd": 32.885997,
                "currencyName": "Uruguayan Peso"
            },
            {
                "currencyCode": "UZS",
                "usdPerUnit": 1.240440897916633E-4,
                "unitsPerUsd": 8061.649706,
                "currencyName": "Uzbekistani Som"
            },
            {
                "currencyCode": "VEF",
                "usdPerUnit": 4.023821831633259E-6,
                "unitsPerUsd": 248519.949899,
                "currencyName": "Venezuelan Bolívar"
            },
            {
                "currencyCode": "VND",
                "usdPerUnit": 4.295569549566577E-5,
                "unitsPerUsd": 23279.8,
                "currencyName": "Vietnamese Dong"
            },
            {
                "currencyCode": "VUV",
                "usdPerUnit": 0.008815990288022987,
                "unitsPerUsd": 113.430252,
                "currencyName": "Ni-Vanuatu Vatu"
            },
            {
                "currencyCode": "WST",
                "usdPerUnit": 0.3834938127108258,
                "unitsPerUsd": 2.607604,
                "currencyName": "Samoan Tala"
            },
            {
                "currencyCode": "XAF",
                "usdPerUnit": 0.0017692212200633747,
                "unitsPerUsd": 565.220442,
                "currencyName": "Central African CFA Franc BEAC"
            },
            {
                "currencyCode": "XAG",
                "usdPerUnit": 14.564520827264783,
                "unitsPerUsd": 0.06866,
                "currencyName": "Silver Ounce"
            },
            {
                "currencyCode": "XAU",
                "usdPerUnit": 1186.2396204033214,
                "unitsPerUsd": 8.43E-4,
                "currencyName": "Gold Ounce"
            },
            {
                "currencyCode": "XCD",
                "usdPerUnit": 0.37002076926577887,
                "unitsPerUsd": 2.702551,
                "currencyName": "East Caribbean Dollar"
            },
            {
                "currencyCode": "XDR",
                "usdPerUnit": 1.3953696055011051,
                "unitsPerUsd": 0.716656,
                "currencyName": "IMF Special Drawing Rights"
            },
            {
                "currencyCode": "XOF",
                "usdPerUnit": 0.001769222472121751,
                "unitsPerUsd": 565.220042,
                "currencyName": "CFA Franc"
            },
            {
                "currencyCode": "XPF",
                "usdPerUnit": 0.009731395292225383,
                "unitsPerUsd": 102.760187,
                "currencyName": "CFP Franc"
            },
            {
                "currencyCode": "YER",
                "usdPerUnit": 0.00399441451431868,
                "unitsPerUsd": 250.349581,
                "currencyName": "Yemeni Rial"
            },
            {
                "currencyCode": "ZAR",
                "usdPerUnit": 0.070783415983589,
                "unitsPerUsd": 14.127603,
                "currencyName": "South African Rand"
            },
            {
                "currencyCode": "ZMW",
                "usdPerUnit": 0.08187325348999071,
                "unitsPerUsd": 12.214001,
                "currencyName": "Zambian Kwacha"
            }],
            "timestamp": "2018-10-01T08:54:06",
            "baseCurrency": "USD"
        }
        """
    }
}