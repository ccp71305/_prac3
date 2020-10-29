package com.inttra.mercury.geography.utility;

import com.inttra.mercury.geography.model.CustomLocation;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
public class CustomLocationDataCreator {
    public static final String INTTRA_OWNED = "1000";
    public static final String CARRIER_COMPANY = "802030";
    public static final String BOOKER_COMPANY = "804050";
    public static final String CARRIER_AND_BOOKER_OWNED = "802030_804050";
    private static Map<Integer, CustomLocation> database;
    static{
        initDatabase();
    }
    
    private static void initDatabase(){
        database = new HashMap<>();
        database.put(1, createCustomLocation(1, Integer.valueOf(1901),"INDG", "INDIA", "India Goa CL", "Goa"));
        database.put(2, createCustomLocation(2, Integer.valueOf(1902),"INDB", "INDIA", "India Mumbai CL", "Bombay"));
        database.put(3, createCustomLocation(3, Integer.valueOf(1903),"INDGJ", "INDIA", "India Gujrat CL", "Gujrat"));
        database.put(4, createCustomLocation(4, Integer.valueOf(1904),"INDBL", "INDONESIA", "Indonesia Bali CL", "Bali"));
        database.put(5, createCustomLocation(5, Integer.valueOf(1905),"INDJ", "INDONESIA", "Indonesia Jambi CL", "Jambi"));
        database.put(6, createCustomLocation(6, Integer.valueOf(1906),"SPNL", "SPAIN", "Spain CL", "Zaragoza"));
        database.put(7, createCustomLocation(7, Integer.valueOf(1907),"SPNC", "SPAIN", "Spain CL2", "Zamora"));
        database.put(8, createCustomLocation(8, Integer.valueOf(1908),"USNYC", "USA", "New York CL", "NYC"));
        database.put(9, createCustomLocation(9, Integer.valueOf(1909), "ZAFSH", "SA", "Foreshore CL", "Foreshore"));
        database.put(10,createCustomLocation(10, Integer.valueOf(1910), "BERLN", "GERMANY", "Berlin CL", "Brandenburg"));
    }
    
    public static List<CustomLocation> getCustomLocations(){
        List<CustomLocation> customLocations = new ArrayList<>();
        customLocations.add(database.get(1));
        customLocations.add(database.get(2));
        customLocations.add(database.get(3));
        customLocations.add(database.get(4));
        customLocations.add(database.get(5));
        customLocations.add(database.get(6));
        customLocations.add(database.get(7));
        return customLocations;
    }
    
    public static List<CustomLocation> getCustomLocations(String companyId){
        List<CustomLocation> customLocations = new ArrayList<>();
        switch(companyId){
            case INTTRA_OWNED:
                customLocations.add(database.get(8));
                break;
            case BOOKER_COMPANY:
                customLocations.add(database.get(9));
                customLocations.add(database.get(10));
                break;
            case CARRIER_COMPANY:
                customLocations.add(database.get(1));
                customLocations.add(database.get(10));
                break;
            case CARRIER_AND_BOOKER_OWNED:
                customLocations.add(database.get(9));
                customLocations.add(database.get(10));
                customLocations.add(database.get(1));
                customLocations.add(database.get(10));
                break;
            default:
                log.debug("Invalid Company Id");
                break;
        }
        return customLocations;
    }
    
    public static CustomLocation getSingleCustomLocation(){
        return database.get(1);
    }
    
    public static CustomLocation createCustomLocation(int cid, Integer countryId,
                                                String unLocCode, String country, String stdName, String subDiv){
        return CustomLocation.builder()
            .id(cid)
            .countryReference(countryId)
            .unlocCode(unLocCode)
            .countryName(country)
            .standardName(stdName)
            .subdivisionName(subDiv)
            .build();
    }
    
    public static Optional<List<CustomLocation>> getOptionalWrappedCustomLocations(String companyType){
        return Optional.of(getCustomLocations(companyType));
    }
}
