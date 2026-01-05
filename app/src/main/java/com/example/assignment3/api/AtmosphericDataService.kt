package com.example.assignment3.api

import com.example.assignment3.data.AtmosphericDataModel
import retrofit2.http.GET
import retrofit2.http.Query

interface AtmosphericDataService {
    /**
     * Fetches atmospheric data for a specified city
     * @param apiKey Authentication key for the API
     * @param cityName Name of the city to fetch data for
     * @param units Measurement units (metric by default)
     * @return Atmospheric data model containing location and conditions
     */
    @GET("current")
    suspend fun retrieveAtmosphericDataByCity(
        @Query("access_key") apiKey: String,
        @Query("query") cityName: String,
        @Query("units") units: String = "m"
    ): AtmosphericDataModel

    /**
     * Fetches atmospheric data for specified coordinates
     * @param apiKey Authentication key for the API
     * @param query Latitude and longitude query string
     * @param units Measurement units (metric by default)
     * @return Atmospheric data model containing location and conditions
     */
    @GET("current")
    suspend fun retrieveAtmosphericDataByCoordinates(
        @Query("access_key") apiKey: String,
        @Query("query") query: String,
        @Query("units") units: String = "m"
    ): AtmosphericDataModel
}
