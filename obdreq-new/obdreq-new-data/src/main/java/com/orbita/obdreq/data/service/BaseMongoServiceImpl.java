package com.orbita.obdreq.data.service;

import com.alibaba.dubbo.common.utils.CollectionUtils;
import com.google.common.collect.Lists;
import com.orbita.obdreq.core.base.entity.BaseMongoEntity;
import com.orbita.obdreq.core.base.service.BaseMongoService;
import com.orbita.obdreq.core.util.EmptyUtils;
import com.orbita.obdreq.core.util.GroupPropertyFilter;
import com.orbita.obdreq.core.util.PropertyFilter;
import com.orbita.obdreq.core.view.PageModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.geo.Polygon;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.aggregation.TypedAggregation;
import org.springframework.data.mongodb.core.geo.GeoJsonMultiPolygon;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.data.mongodb.core.geo.GeoJsonPolygon;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

import java.lang.reflect.ParameterizedType;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.regex.Pattern;

public abstract class BaseMongoServiceImpl<T extends BaseMongoEntity> implements BaseMongoService<T> {

    @Autowired
    private MongoTemplate mongoTemplate;

    public MongoTemplate getTemplate() {
        return mongoTemplate;
    }

    @SuppressWarnings("unchecked")
    public Class<T> getEntityClass() {
        return (Class<T>) ((ParameterizedType) getClass().getGenericSuperclass()).getActualTypeArguments()[0];
    }

    @Override
    public T findOne(String id) {
        return getTemplate().findById(id, getEntityClass());
    }

    @Override
    public List<T> find() {
        return getTemplate().findAll(getEntityClass());
    }

    @Override
    public List<T> find(Collection<String> ids) {
        return getTemplate().find(new Query(Criteria.where("_id").in(ids)), getEntityClass());
    }

    @Override
    public void save(T entity) {
        entity.setUpdateTime(new Date());
        getTemplate().save(entity);
    }

    @Override
    public void save(Collection<T> entities) {
        entities.forEach(this::save);
    }

    @Override
    public void delete(T entity) {
        getTemplate().remove(entity);
    }

    @Override
    public void delete(Collection<String> ids) {
        getTemplate().remove(new Query(Criteria.where("_id").in(ids)), getEntityClass());
    }

    @Override
    public PageModel<T> findPage(Integer pageNumber, Integer pageSize, Sort sort) {
        return findPageByRegex(pageNumber, pageSize, null, null, sort);
    }

    @Override
    public PageModel<T> findPageByRegex(Integer pageNumber, Integer pageSize, String searchField, String searchValue, Sort sort) {
        Query query = new Query();

        if (EmptyUtils.isNotEmpty(searchField) && EmptyUtils.isNotEmpty(searchValue)) {
            query.addCriteria(Criteria.where(searchField).regex(searchValue));
        }
        int total = Math.toIntExact(getTemplate().count(query, getEntityClass()));

        query.with(sort).skip(pageNumber * pageSize).limit(pageSize);
        List<T> elements = getTemplate().find(query, getEntityClass());
        PageModel<T> pageModel = new PageModel<>();
        pageModel.setElements(elements);
        pageModel.setPageNumber(pageNumber);
        pageModel.setPageSize(pageSize);
        pageModel.setTotalElements(total);
        pageModel.setTotalPages((int) Math.ceil(total * 1.0 / pageSize));

        return pageModel;
    }

    @Override
    public List<T> findByGroup( GroupPropertyFilter groupPropertyFilter, String order) {
        Query query = new Query(buildCriteriaByGroupProperty(groupPropertyFilter));
        // 排序
        if (EmptyUtils.isNotEmpty(order)) {
            List<Sort.Order> orderList = parseOrder(order);
            if (EmptyUtils.isNotEmpty(orderList)) {
                query.with(new Sort(orderList));
            }
        }

        List<T> content = mongoTemplate.find(query, getEntityClass());
        return content;
    }

    @Override
    public  PageModel<T> findPage(int pageNo, int pageSize, GroupPropertyFilter andFilter, GroupPropertyFilter orFilter, Sort sort) {
        List<T> content=Lists.newArrayList();
        TypedAggregation<T> agg = Aggregation.newAggregation(getEntityClass(),
                Aggregation.match(buildCriteriaByGroupProperty(andFilter)),
                Aggregation.match(buildCriteriaByGroupProperty(orFilter)),
                Aggregation.match(buildCriteriaByGroupProperty(GroupPropertyFilter
                        .buildDefaultAndGroupFilter(new PropertyFilter(PropertyFilter.MatchType.EQ, "disabled", false)))),
                Aggregation.sort(sort));
        AggregationResults<T> results = getTemplate().aggregate(agg,  getEntityClass());
        if (results != null && results.getMappedResults().size() > 0) {
            content = results.getMappedResults();
        }


        return new PageModel<T>(pageSize, pageNo, getCount(andFilter,orFilter), content);
    }



    @Override
    public Integer getCount(GroupPropertyFilter andFilter, GroupPropertyFilter orFilter) {
        int data = 0;
        TypedAggregation<T> agg = Aggregation.newAggregation(getEntityClass(),
                Aggregation.match(buildCriteriaByGroupProperty(andFilter)),
                Aggregation.match(buildCriteriaByGroupProperty(orFilter)),
                Aggregation.match(buildCriteriaByGroupProperty(GroupPropertyFilter
                        .buildDefaultAndGroupFilter(new PropertyFilter(PropertyFilter.MatchType.EQ, "disabled", false)))));
        AggregationResults<T> results = getTemplate().aggregate(agg,  getEntityClass());
        if (results != null && results.getMappedResults().size() > 0) {
            data = results.getMappedResults().size();
        }

        return data;
    }



    @Override
    public PageModel<T> findPage(int pageNo, int pageSize, GroupPropertyFilter groupPropertyFilter, String order) {
        Query query = new Query(buildCriteriaByGroupProperty(groupPropertyFilter));
        // 排序
        if (EmptyUtils.isNotEmpty(order)) {
            List<Sort.Order> orderList = parseOrder(order);
            if (EmptyUtils.isNotEmpty(orderList)) {
                query.with(new Sort(orderList));
            }
        }
        // 查询总记录数
        Long count = mongoTemplate.count(query, getEntityClass());

        // 设置分页信息
        query.skip(pageNo * pageSize);
        query.limit(pageSize);
        // 封装结果数据
        List<T> content = mongoTemplate.find(query, getEntityClass());
        return new PageModel<T>(pageSize, pageNo, count.intValue(), content);
    }

    private List<Sort.Order> parseOrder(String order) {
        List<Sort.Order> list = null;
        if (EmptyUtils.isNotEmpty(order)) {
            list = new ArrayList<Sort.Order>();
            // 共有几组排序字段
            String[] fields = order.split(",");
            Sort.Order o = null;
            String[] item = null;
            for (int i = 0; i < fields.length; i++) {
                if (EmptyUtils.isEmpty(fields[i])) {
                    continue;
                }
                item = fields[i].split(" ");
                if (item.length == 1) {
                    o = new Sort.Order(Sort.Direction.ASC, item[0]);
                } else if (item.length == 2) {
                    o = new Sort.Order("desc".equalsIgnoreCase(item[1]) ? Sort.Direction.DESC : Sort.Direction.ASC, item[0]);
                } else {
                    throw new RuntimeException("排序字段参数解析出错");
                }
                list.add(o);
            }
        }
        return list;
    }

    @Override
    public Criteria buildCriteriaByGroupProperty(GroupPropertyFilter groupPropertyFilter) {
        List<PropertyFilter> filters = groupPropertyFilter.convertToPropertyFilters();
        Criteria criteria = new Criteria();
        Criteria[][] list = new Criteria[filters.size()][];
        if (CollectionUtils.isNotEmpty(filters)) {
            // Query and Projection Operators:
            // https://docs.mongodb.org/manual/reference/operator/query/
            for (int j = 0; j < filters.size(); j++) {// PropertyFilter filter : filters
                Object matchValue = filters.get(j).getMatchValue();
                if (matchValue == null) {
                    continue;
                }
                String[] propertyNames = filters.get(j).getConvertedPropertyNames();
                list[j] = new Criteria[propertyNames.length];
                for (int i = 0; i < propertyNames.length; i++) {
                    // String propertyName : propertyNames
                    Pattern pattern = null;
                    if (!(matchValue instanceof Polygon)) {
                        pattern = Pattern.compile(matchValue.toString(), Pattern.CASE_INSENSITIVE);
                    }

                    switch (filters.get(j).getMatchType()) {
                        case EQ:
                            list[j][i] = Criteria.where(propertyNames[i]).is(matchValue);
                            break;
                        case NE:
                            list[j][i] = Criteria.where(propertyNames[i]).ne(matchValue);
                            break;
                        case BK:
                            list[j][i] = Criteria.where(propertyNames[i]).is(null)
                                    .orOperator(Criteria.where(propertyNames[i]).is(""));
                            break;
                        case NB:
                            list[j][i] = Criteria.where(propertyNames[i]).ne("").ne(null);
                            break;
                        case NU:
                            list[j][i] = Criteria.where(propertyNames[i]).not();
                            break;
                        case NN:
                            // queryItem.put(propertyName, 1);
                            list[j][i] = Criteria.where(propertyNames[i]).ne(null);
                            break;
                        case CN:
                            list[j][i] = Criteria.where(propertyNames[i]).regex(pattern);
                            break;
                        /*
                         * case NC: //list[j][i]=Criteria.where(propertyNames[i]).; break; case BW:
                         * list[j][i]=Criteria.where(propertyNames[i]).; break; case BN:
                         * queryItem.put(propertyName, new BasicDBObject("$not", new
                         * BasicDBObject("$regex", "^" + matchValue).append("$options", "i"))); break;
                         * case EW: queryItem.put(propertyName, new BasicDBObject("$regex", matchValue +
                         * "$").append("$options", "i")); break; case EN: queryItem.put(propertyName,
                         * new BasicDBObject("$not", new BasicDBObject("$regex", matchValue +
                         * "$").append("$options", "i"))); break; case BT:
                         * Assert.isTrue(matchValue.getClass().isArray(), "Match value must be array");
                         * Object[] matchValues = (Object[]) matchValue;
                         * Assert.isTrue(matchValues.length == 2, "Match value must have two value");
                         * List<BasicDBObject> andList = Lists.newArrayList(); andList.add(new
                         * BasicDBObject(propertyName, new BasicDBObject("$gte", matchValue)));
                         * andList.add(new BasicDBObject(propertyName, new BasicDBObject("$gle",
                         * matchValue))); queryItem.put("$and", andList); break;
                         */
                        case GT:
                            list[j][i] = Criteria.where(propertyNames[i]).gt(pattern);
                            break;
                        case GE:
                            if (matchValue instanceof Date) {
                                list[j][i] = Criteria.where(propertyNames[i]).gte(matchValue);
                            } else {
                                list[j][i] = Criteria.where(propertyNames[i]).gte(pattern);
                            }

                            break;
                        case LT:
                            list[j][i] = Criteria.where(propertyNames[i]).lt(pattern);
                            break;
                        case LE:
                            if (matchValue instanceof Date) {

                                list[j][i] = Criteria.where(propertyNames[i]).lte(matchValue);
                            } else if (matchValue instanceof Number) {
                                list[j][i] = Criteria.where(propertyNames[i]).lte(matchValue);
                            } else {
                                list[j][i] = Criteria.where(propertyNames[i]).lte(pattern);
                            }

                            break;
                        case IN:
                            list[j][i] = Criteria.where(propertyNames[i]).in(pattern);
                            break;
                        case WINTHIN:
                            if (matchValue instanceof Polygon) {
                                list[j][i] = Criteria.where(propertyNames[i]).within((Polygon) matchValue);
                            }

                            break;
                        case INTERSERCTS:
                            if (matchValue instanceof GeoJsonMultiPolygon) {
                                list[j][i] = Criteria.where(propertyNames[i]).intersects((GeoJsonMultiPolygon) matchValue);
                            } else if (matchValue instanceof GeoJsonPolygon) {
                                list[j][i] = Criteria.where(propertyNames[i]).intersects((GeoJsonPolygon) matchValue);
                            }
                            break;
                        case NEAR:
                            list[j][i] = Criteria.where(propertyNames[i]).nearSphere((GeoJsonPoint) matchValue);
                            break;
                        default:
                            throw new UnsupportedOperationException(
                                    "Undefined PropertyFilter MatchType: " + filters.get(j).getMatchType());
                    }
                }
            }
            Criteria[] c;
            int len = 0;
            for (Criteria[] element : list) {
                len += element.length;
            }
            c = new Criteria[len];
            int index = 0;
            for (Criteria[] array : list) {
                for (Criteria element : array) {
                    c[index++] = element;
                }
            }
            if (groupPropertyFilter.getGroupType().equals(GroupPropertyFilter.GROUP_OPERATION_OR)) {
                criteria.orOperator(c);
            } else {
                criteria.andOperator(c);
            }
        }
        // System.err.println(criteria.getCriteriaObject());
        return criteria;
    }




}
