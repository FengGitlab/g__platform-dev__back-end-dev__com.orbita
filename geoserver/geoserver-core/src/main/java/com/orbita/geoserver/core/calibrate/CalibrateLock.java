package com.orbita.geoserver.core.calibrate;

import lombok.Data;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Data
@Document(collection = "calibrate_lock")
@CompoundIndexes({
        @CompoundIndex(name = "index_userKey", def = "{'userKey':-1}"),
        @CompoundIndex(name = "index_geoKey", def = "{'geoKey':-1}"),
        @CompoundIndex(name = "index_calibrateState", def = "{'calibrateState':-1}")
})
public class CalibrateLock {

    private String userKey;

    private String geoKey;

    private Date time;

    private LockStateEnum lockState;

    public enum LockStateEnum {

        LOCK,

        FREE

    }

}
