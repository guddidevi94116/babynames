package com.mountotech.babynames.data

import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object NameRepository {
    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(logging)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl("https://babynames.netstudy.in/api/")
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val api = retrofit.create(BabyNamesApi::class.java)

    suspend fun getNamesByOriginLetterAndGender(origin: String, letter: String, gender: String): List<BabyNameSummary> {
        return try {
            val apiGender = when (gender.lowercase()) {
                "boy" -> "male"
                "girl" -> "female"
                else -> gender.lowercase()
            }
            
            val apiOrigin = when (origin.lowercase()) {
                "indian" -> "sanskrit"
                else -> origin.ifBlank { null }
            }
            
            // Fetch by full string from API as requested
            val apiLetter = if (letter.isNotEmpty()) letter else null
            
            val response = api.getNames(apiLetter, apiOrigin, apiGender)
            val allResults = response.results ?: emptyList()

            // Filter locally for the full word prefix
            val filtered = if (letter.length > 1) {
                allResults.filter { it.name.startsWith(letter, ignoreCase = true) }
            } else {
                allResults
            }

            filtered.distinctBy { it.name.trim().lowercase() }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getCombinedNames(fatherName: String, motherName: String, gender: String): List<BabyNameSummary> {
        val fLetter = fatherName.trim().take(1)
        val mLetter = motherName.trim().take(1)
        
        if (fLetter.isEmpty() || mLetter.isEmpty()) return emptyList()

        val apiGender = when (gender.lowercase()) {
            "boy" -> "male"
            "girl" -> "female"
            else -> "male"
        }

        return try {
            coroutineScope {
                val fatherLetterNamesDeferred = async { api.getNames(fLetter, null, apiGender).results ?: emptyList() }
                val motherLetterNamesDeferred = async { api.getNames(mLetter, null, apiGender).results ?: emptyList() }

                val fatherLetterNames = fatherLetterNamesDeferred.await()
                val motherLetterNames = motherLetterNamesDeferred.await()

                val mChunks = motherName.lowercase().windowed(2).filter { it.length == 2 }
                val fChunks = fatherName.lowercase().windowed(2).filter { it.length == 2 }

                val filteredFatherLetterNames = fatherLetterNames.filter { nameObj ->
                    val nameLower = nameObj.name.lowercase()
                    mChunks.any { chunk -> nameLower.contains(chunk) }
                }

                val filteredMotherLetterNames = motherLetterNames.filter { nameObj ->
                    val nameLower = nameObj.name.lowercase()
                    fChunks.any { chunk -> nameLower.contains(chunk) }
                }

                (filteredFatherLetterNames + filteredMotherLetterNames).distinctBy { it.name.trim().lowercase() }
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getNameDetail(name: String): BabyNameDetail? {
        return try {
            api.getNameDetail(name.trim().lowercase())
        } catch (e: Exception) {
            null
        }
    }
}
