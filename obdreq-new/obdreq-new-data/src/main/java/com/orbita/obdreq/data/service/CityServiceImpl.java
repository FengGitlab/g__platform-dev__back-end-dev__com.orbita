package com.orbita.obdreq.data.service;

import com.alibaba.dubbo.config.annotation.Service;
import com.orbita.obdreq.core.data.entity.City;
import com.orbita.obdreq.core.data.service.CityService;
import com.orbita.obdreq.data.dao.CityDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Component
public class CityServiceImpl extends BaseMysqlServiceImpl<City> implements CityService {

    @Autowired
    private CityDao cityDao;

    public CityDao getDao() {
        return cityDao;
    }

    public City findByCode(String code) {
        return cityDao.findByCode(code);
    }

    public List<City> findByParentId(Long id) {
        return cityDao.findByParentId(id);
    }

    public List<City> findByKeyword(String keyword) {
        return cityDao.findByKeyword(keyword);
    }

    @Transactional(readOnly = true)
    public List<City> findByKeywordAndId(String keyword, Long id) {
        City one = null;
        List<City> cityList = new ArrayList<City>();
        if (0 == id) {
            cityList = cityDao.findByKeyword(keyword);
            for (City city : cityList) {
                if (city.getParent() != null) {
                    String firtParentName = city.getParent().getName();
                    if (city.getParent().getParent() != null) {
                        city.setName(
                                city.getName() + "," + firtParentName + "," + city.getParent().getParent().getName());
                    } else {
                        city.setName(city.getName() + "," + firtParentName);
                    }
                }
            }
        } else {
            one = cityDao.findById(id).get();
            cityList = cityDao.findByParentId(id);
            if (cityList == null || cityList.size() == 0) {// 处于第三级(区、县)
                String firtParentName = one.getParent().getName();
                if (one.getParent().getParent() != null) {
                    one.setName(one.getName() + "," + firtParentName + "," + one.getParent().getParent().getName());
                }
                // 需要重新new ，因为cityList可能为null
                cityList = new ArrayList<City>();
                cityList.add(one);
                return cityList;
            }
            if (one.getParent() == null) {// 处于第一级（省）
                for (City city : cityList) {
                    city.setName(city.getName() + "," + one.getName());
                }
            } else {// 处于第二级（市）
                String name = one.getParent().getName();
                for (City city : cityList) {
                    city.setName(city.getName() + "," + one.getName() + "," + name);
                }

                one.setName(one.getName() + "," + one.getParent().getName());

            }
            // 将前一个结果放入第一个结果中
            cityList.add(0, one);
        }
        return cityList;
    }

    @Transactional(readOnly = true)
    public List<City> findByKeywordAndId(String keyword) {

        return cityDao.findByKeyword(keyword);
    }

}
