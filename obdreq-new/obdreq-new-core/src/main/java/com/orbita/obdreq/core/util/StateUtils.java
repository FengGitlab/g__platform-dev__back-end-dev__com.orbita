package com.orbita.obdreq.core.util;

import java.io.Serializable;
import java.util.Map;

import com.alibaba.fastjson.JSONObject;
import com.orbita.obdreq.core.annotation.MetaData;

import lombok.Getter;

public class StateUtils {
	
	@Getter
	public enum YKState implements Serializable {
		//运控状态
		@MetaData(value = "待审核")//"WAITING":WAITING
	    WAITING("待审核"),
	    @MetaData(value = "已受理")
	    ACCEPTED("已受理"),
	    @MetaData(value = "拍摄中")
	    SHOOTING("拍摄中"),
	    @MetaData(value = "已拍摄")
	    SHOOTED("已拍摄"),
	    @MetaData(value = "拍摄失败")
	    SHOOT_FAIL("拍摄失败"),
	    @MetaData(value = "暂缓/拒绝")
	    REFUSED("暂缓/拒绝");
	    private String comment;

	    YKState(String comment) {
	        this.comment = comment;
	    }
	}
	
	@Getter
	public enum SCState implements Serializable {
		//数据生产状态
		@MetaData(value = "未生产")
		PRODUCING("未生产"),
		@MetaData(value = "已生产")
		PRODUCED("已生产"),
		@MetaData(value = "生产失败")
		PRODUCE_FAILED("生产失败");

	    private String comment;

	    SCState(String comment) {
	        this.comment = comment;
	    }
	}
	
	@Getter
	public enum SGState implements Serializable {
		//数管状态
		@MetaData(value = "质检中")
		CHECKING("质检中"),
	    @MetaData(value = "已质检并入库")
	    STORED("已入库"),

	    @MetaData(value = "质检失败")
	    CHECK_FAILED("质检失败");

	    private String comment;

	    SGState(String comment) {
	        this.comment = comment;
	    }
	}
	
	@Getter
	public enum Ordertate implements Serializable {
		//订单状态
		@MetaData(value = "待审核")//"WAITING":WAITING
	    WAITING("待审核"),
	    @MetaData(value = "已受理")
	    ACCEPTED("已受理"),
	    @MetaData(value = "拍摄中")
	    SHOOTING("拍摄中"),
	    @MetaData(value = "已拍摄")
	    SHOOTED("已拍摄"),
	    @MetaData(value = "拍摄失败")
	    SHOOT_FAIL("拍摄失败"),
	    @MetaData(value = "暂缓/拒绝")
	    REFUSED("暂缓/拒绝"),
	    @MetaData(value = "未生产")
		PRODUCING("未生产"),
		@MetaData(value = "已生产")
		PRODUCED("已生产"),
		@MetaData(value = "生产失败")
		PRODUCE_FAILED("生产失败"),
		@MetaData(value = "质检中")
		CHECKING("质检中"),

	    @MetaData(value = "已质检并入库")
	    STORED("已质检并入库"),

	    @MetaData(value = "质检失败")
	    CHECK_FAILED("质检失败"),
		@MetaData(value = "成功完成")
		SUCCESS("成功完成"),
		@MetaData(value = "放弃")
		ABANDON("放弃");

	    private String comment;

	    Ordertate(String comment) {
	        this.comment = comment;
	    }
	}
	public static  Map<Enum<?>, String> toJson(Class<? extends Enum> enumClass){
		return EnumUtils.getEnumDataMap(enumClass);
	}
	
	public static void main(String[] args) {
		System.err.println(toJson(Ordertate.class));
		//System.err.println(JSONObject.toJSONString(EnumUtils.getEnumDataMap(StateUtils.YKState.class)));
	}
}
