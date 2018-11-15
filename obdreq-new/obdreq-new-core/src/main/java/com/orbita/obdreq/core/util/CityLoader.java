package com.orbita.obdreq.core.util;

import com.vividsolutions.jts.geom.Coordinate;
import com.vividsolutions.jts.geom.MultiLineString;
import com.vividsolutions.jts.geom.MultiPolygon;
import org.geotools.data.shapefile.ShapefileDataStore;
import org.geotools.data.simple.SimpleFeatureCollection;
import org.geotools.data.simple.SimpleFeatureIterator;
import org.geotools.data.simple.SimpleFeatureSource;
import org.opengis.feature.Property;
import org.opengis.feature.simple.SimpleFeature;

import java.nio.charset.Charset;
import java.util.*;

public class CityLoader {

    private CityLoader() {
    }

    public static List<Map<String, Object>> getShpatt(ShapefileDataStore shpDataStore) {
        if (shpDataStore == null) {
            return null;
        }
        List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
        try {//设置字符编码
            Charset charset = Charset.forName("GBK");
            shpDataStore.setCharset(charset);
            String typeName = shpDataStore.getTypeNames()[0];
            SimpleFeatureSource featureSource = null;
            featureSource = shpDataStore.getFeatureSource(typeName);
            SimpleFeatureCollection result = featureSource.getFeatures();
            SimpleFeatureIterator itertor = result.features();
            while (itertor.hasNext()) {
                Map<String, Object> data = new HashMap<String, Object>();
                SimpleFeature feature = itertor.next();
                Collection<Property> p = feature.getProperties();
                for (Property pro : p) {
                    String field = pro.getName().toString();
                    field = field.equals("the_geom") ? "wkt" : field;
                    Coordinate[] coordinate = null;
                    if (pro.getValue() instanceof MultiLineString) {
                        data.put("type", "LineString");
                        coordinate = ((MultiLineString) pro.getValue()).getCoordinates();
                    } else if (pro.getValue() instanceof MultiPolygon) {
                        data.put("type", "Polygon");
                        coordinate = ((MultiPolygon) pro.getValue()).getCoordinates();
                    }
                    data.put(field, coordinate);
                }
                list.add(data);
            }
            itertor.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

}
