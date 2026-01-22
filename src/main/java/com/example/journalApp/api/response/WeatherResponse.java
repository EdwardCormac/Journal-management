package com.example.journalApp.api.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;

@Getter
@Setter
public class WeatherResponse {
    public Current current;

    @Getter
    @Setter
    public class Current{
        public int temperature;
        @JsonProperty("weather_code")
        public int weatherCode;
        @JsonProperty("weather_description")
        public ArrayList<String> weatherDescriptions;
        @JsonProperty("feelslike")
        public int feelsLike;
        public int visibility;
        @JsonProperty("is_day")
        public String isDay;
    }
}
