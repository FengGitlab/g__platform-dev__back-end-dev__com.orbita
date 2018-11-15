/**
 * Copyright (c) 2012
 */
package com.orbita.obdreq.core.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;

import java.util.*;

/**
 * 用于jqGrid自定义高级查询条件封装条件组合
 */
public class GroupPropertyFilter {

    private static ObjectMapper objectMapper = new ObjectMapper();

    public static final String GROUP_OPERATION_AND = "and";
    public static final String GROUP_OPERATION_OR = "or";

    /**
     * 组合类型:AND/OR
     */
    private String groupType = GROUP_OPERATION_AND;

    /**
     * 组合条件列表
     */
    private List<PropertyFilter> filters = Lists.newArrayList();

    /**
     * 强制追加AND条件列表
     */
    private List<PropertyFilter> forceAndFilters = Lists.newArrayList();

    /**
     * 组合条件组
     */
    private List<GroupPropertyFilter> groups = Lists.newArrayList();

    public List<GroupPropertyFilter> getGroups() {
        return groups;
    }

    public void setGroups(List<GroupPropertyFilter> groups) {
        this.groups = groups;
    }

    public String getGroupType() {
        return groupType;
    }

    public void setGroupType(String groupType) {
        this.groupType = groupType;
    }

    public List<PropertyFilter> getFilters() {
        return filters;
    }

    public void setFilters(List<PropertyFilter> filters) {
        this.filters = filters;
    }

    public List<PropertyFilter> getForceAndFilters() {
        return forceAndFilters;
    }

    private GroupPropertyFilter() {
    }

    private GroupPropertyFilter(String groupType) {
        this.groupType = groupType;
    }

    public GroupPropertyFilter append(GroupPropertyFilter... groups) {
        this.groups.addAll(Lists.newArrayList(groups));
        return this;
    }

    public GroupPropertyFilter append(PropertyFilter... filters) {
        this.filters.addAll(Lists.newArrayList(filters));
        return this;
    }

    public GroupPropertyFilter forceAnd(PropertyFilter... filters) {
        this.forceAndFilters.addAll(Lists.newArrayList(filters));
        return this;
    }

    public static GroupPropertyFilter buildDefaultAndGroupFilter(List<PropertyFilter> filters) {
        GroupPropertyFilter dpf = new GroupPropertyFilter(GROUP_OPERATION_AND);
        dpf.setFilters(filters);
        return dpf;
    }

    public static GroupPropertyFilter buildDefaultAndGroupFilter(PropertyFilter... filters) {
        GroupPropertyFilter dpf = new GroupPropertyFilter(GROUP_OPERATION_AND);
        if (filters != null && filters.length > 0) {
            dpf.setFilters(Lists.newArrayList(filters));
        }
        return dpf;
    }

    public static GroupPropertyFilter buildDefaultOrGroupFilter(PropertyFilter... filters) {
        GroupPropertyFilter dpf = new GroupPropertyFilter(GROUP_OPERATION_OR);
        if (filters != null && filters.length > 0) {
            dpf.setFilters(Lists.newArrayList(filters));
        }
        return dpf;
    }

    private static void convertJqGridToFilter(Class<?> entityClass, GroupPropertyFilter jqGroupPropertyFilter, JqGridSearchFilter jqFilter) {
        jqGroupPropertyFilter.setGroupType(jqFilter.getGroupOp().equalsIgnoreCase("OR") ? GROUP_OPERATION_OR : GROUP_OPERATION_AND);

        List<JqGridSearchRule> rules = jqFilter.getRules();
        List<PropertyFilter> filters = Lists.newArrayList();
        for (JqGridSearchRule rule : rules) {
            if (StringUtils.isBlank(rule.getData())) {
                continue;
            }
            PropertyFilter filter = new PropertyFilter(entityClass, rule.getOp().toUpperCase() + "_" + rule.getField(), rule.getData());
            filters.add(filter);
        }
        jqGroupPropertyFilter.setFilters(filters);

        List<JqGridSearchFilter> groups = jqFilter.getGroups();
        for (JqGridSearchFilter group : groups) {
            GroupPropertyFilter jqChildGroupPropertyFilter = new GroupPropertyFilter();
            jqGroupPropertyFilter.getGroups().add(jqChildGroupPropertyFilter);
            convertJqGridToFilter(entityClass, jqChildGroupPropertyFilter, group);
        }
    }

    /**
     * filters =
     * {"groupOp":"AND","rules":[{"field":"code","op":"eq","data":"123"}]}
     */
    public static class JqGridSearchFilter {
        private String groupOp;
        private List<JqGridSearchRule> rules = Lists.newArrayList();
        private List<JqGridSearchFilter> groups = Lists.newArrayList();

        public List<JqGridSearchFilter> getGroups() {
            return groups;
        }

        public void setGroups(List<JqGridSearchFilter> groups) {
            this.groups = groups;
        }

        public String getGroupOp() {
            return groupOp;
        }

        public void setGroupOp(String groupOp) {
            this.groupOp = groupOp;
        }

        public List<JqGridSearchRule> getRules() {
            return rules;
        }

        public void setRules(List<JqGridSearchRule> rules) {
            this.rules = rules;
        }
    }

    public static class JqGridSearchRule {
        private String field;

        /**
         * [
         * 'eq','ne','lt','le','gt','ge','bw','bn','in','ni','ew','en','cn','nc'
         * ] The corresponding texts are in language file and mean the
         * following: ['equal','not equal', 'less', 'less or
         * equal','greater','greater or equal', 'begins with','does not begin
         * with','is in','is not in','ends with','does not end
         * with','contains','does not contain']
         */
        private String op;
        private String data;

        public String getField() {
            return field;
        }

        public void setField(String field) {
            this.field = field;
        }

        public String getOp() {
            return op;
        }

        public void setOp(String op) {
            this.op = op;
        }

        public String getData() {
            return data;
        }

        public void setData(String data) {
            this.data = data;
        }
    }

    /**
     * 判断当前是没有提供任何参数的默认查询
     * 一般用于父子结构类型数据根据无参数判断追加parent==null的查询条件
     *
     * @return
     */
    public boolean isEmptySearch() {
        if (EmptyUtils.isEmpty(filters) && EmptyUtils.isEmpty(groups)) {
            return true;
        }
        Set<PropertyFilter> mergeFileters = new HashSet<>();
        mergeFileters.addAll(filters);
        for (GroupPropertyFilter group : groups) {
            mergeFileters.addAll(group.getFilters());
            mergeFileters.addAll(group.getForceAndFilters());
        }
        for (PropertyFilter filter : mergeFileters) {
            //FETCH类型不算有效的查询条件，忽略掉
            if (!filter.getMatchType().equals(PropertyFilter.MatchType.FETCH)) {
                return false;
            }
        }
        return true;
    }

    /**
     * 转换为Key-Value的Map结构数据
     *
     * @return
     */
    public Map<String, Object> convertToMapParameters() {
        Map<String, Object> parameters = new HashMap<>();
        List<PropertyFilter> propertyFilters = Lists.newArrayList();
        propertyFilters.addAll(this.getFilters());
        if (EmptyUtils.isNotEmpty(this.getGroups())) {
            for (GroupPropertyFilter group : this.getGroups()) {
                if (EmptyUtils.isEmpty(group.getFilters()) && EmptyUtils.isEmpty(group.getForceAndFilters())) {
                    continue;
                }
                propertyFilters.addAll(group.getFilters());
            }
        }
        for (PropertyFilter propertyFilter : propertyFilters) {
            String name = propertyFilter.getConvertedPropertyName();
            //把.分隔转换为_形式，以便在MyBatis中引用
            name = name.replaceAll("\\.", "_");
            parameters.put(name, propertyFilter.getMatchValue());
        }
        return parameters;
    }

    /**
     * 转换为PropertyFilter查询集合，用于传递给MyBatis作为动态查询参数
     * 注意限制：仅考虑最常用的一个层次的查询调整合并处理，暂不支持复杂的多级嵌套层次查询
     *
     * @return
     */
    public List<PropertyFilter> convertToPropertyFilters() {
        List<PropertyFilter> propertyFilters = new ArrayList<>();
        propertyFilters.addAll(this.getFilters());
        if (EmptyUtils.isNotEmpty(this.getGroups())) {
            for (GroupPropertyFilter group : this.getGroups()) {
                if (EmptyUtils.isEmpty(group.getFilters()) && EmptyUtils.isEmpty(group.getForceAndFilters())) {
                    continue;
                }
                propertyFilters.addAll(group.getFilters());
            }
        }
        return propertyFilters;
    }
}
