/*
 *   Copyright 2025 pangju666
 *
 *    Licensed under the Apache License, Version 2.0 (the "License");
 *    you may not use this file except in compliance with the License.
 *    You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 *    Unless required by applicable law or agreed to in writing, software
 *    distributed under the License is distributed on an "AS IS" BASIS,
 *    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *    See the License for the specific language governing permissions and
 *    limitations under the License.
 */

package io.github.pangju666.commons.geo.lang;

import org.apache.sis.referencing.CommonCRS;
import org.locationtech.jts.geom.GeometryFactory;
import org.opengis.referencing.crs.GeographicCRS;

import java.math.BigDecimal;

/**
 * 地理信息相关常量
 *
 * <p>
 * 定义地理信息处理中常用的常量与坐标参考系统入口，包括：
 * <ul>
 *   <li><strong>度分秒与方向符号</strong>：经纬度格式化输出与半球标识</li>
 *   <li><strong>全球经纬度范围</strong>：坐标合法性校验的绝对上下界</li>
 *   <li><strong>地球物理常数</strong>：平均半径、纬度方向1度对应米数，供距离换算复用</li>
 *   <li><strong>克拉索夫斯基椭球体参数</strong>：GCJ02 加密算法使用的椭球体参数（长半轴、偏心率平方）</li>
 *   <li><strong>坐标参考系统</strong>：{@link #getWGS84CRS()} 提供 WGS84 {@link GeographicCRS} 单例</li>
 *   <li><strong>JTS几何工厂</strong>：{@link #getGeometryFactory()} 提供全局复用的 {@link GeometryFactory} 单例</li>
 * </ul>
 * </p>
 *
 * @author pangju666
 * @since 1.0.0
 */
public class GeoConstants {
	/**
	 * 度符号(°)
	 * <p>用于表示经纬度的度单位</p>
	 *
	 * @since 1.1.0
	 */
	public static final char DEGREE_CHAR = '°';
	/**
	 * 分符号(')
	 * <p>用于表示经纬度的分单位</p>
	 *
	 * @since 1.0.0
	 */
	public static final char MINUTE_CHAR = '\'';
	/**
	 * 秒符号(")
	 * <p>用于表示经纬度的秒单位</p>
	 *
	 * @since 1.0.0
	 */
	public static final char SECONDS_CHAR = '\"';
	/**
	 * 北方标识符(N)
	 * <p>用于表示北纬或向北方向</p>
	 *
	 * @since 1.1.0
	 */
	public static final char NORTH_CHAR = 'N';
	/**
	 * 南方标识符(S)
	 * <p>用于表示南纬或向南方向</p>
	 *
	 * @since 1.0.0
	 */
	public static final char SOUTH_CHAR = 'S';
	/**
	 * 东方标识符(E)
	 * <p>用于表示东经或向东方向</p>
	 *
	 * @since 1.0.0
	 */
	public static final char EAST_CHAR = 'E';
	/**
	 * 西方标识符(W)
	 * <p>用于表示西经或向西方向</p>
	 *
	 * @since 1.0.0
	 */
	public static final char WEST_CHAR = 'W';

	/**
	 * 全球最小纬度值(-90°)
	 * <p>南极点纬度，纬度合法值域下限</p>
	 *
	 * @since 1.0.0
	 */
	public static final double MIN_LATITUDE = -90;
	/**
	 * 全球最大纬度值(90°)
	 * <p>北极点纬度，纬度合法值域上限</p>
	 *
	 * @since 1.0.0
	 */
	public static final double MAX_LATITUDE = 90;
	/**
	 * 全球最小经度值(-180°)
	 * <p>经度合法值域下限，-180°与180°为同一条经线</p>
	 *
	 * @since 1.0.0
	 */
	public static final double MIN_LONGITUDE = -180;
	/**
	 * 全球最大经度值(180°)
	 * <p>经度合法值域上限，-180°与180°为同一条经线</p>
	 *
	 * @since 1.0.0
	 */
	public static final double MAX_LONGITUDE = 180;

	/**
	 * 地球平均半径（米）
	 * <p>
	 * 用于球面距离计算的地球平均半径值（Haversine公式常用）。
	 * </p>
	 * <p>
	 * 注意：GCJ02 加密算法使用克拉索夫斯基椭球体参数，与此平均半径不同。
	 * </p>
	 *
	 * @since 1.1.0
	 */
	public static final double EARTH_RADIUS_METER = 6371000.0;
	/**
	 * 纬度方向1度对应的近似米数（111320.0米，约111.32km）
	 * <p>
	 * 用于粗略的度米换算；该值随纬度变化，赤道附近精度最好。
	 * <strong>不可直接用于经度方向换算</strong>，经度每度距离和纬度强相关。
	 * </p>
	 *
	 * @since 1.1.0
	 */
	public static final double METER_PER_DEGREE_LAT = 111320.0;
	/**
	 * 克拉索夫斯基椭球体长半轴
	 * <p>
	 * 单位：米，标准值：6378245.0
	 * </p>
	 * <p>
	 * GCJ02 加密算法使用的椭球体参数。
	 * </p>
	 * <p>
	 * 注意：这是克拉索夫斯基椭球体参数，不是 WGS84 椭球体参数。
	 * </p>
	 *
	 * @since 1.1.0
	 */
	public static final double KRASOVSKY_A = 6378245.0;
	/**
	 * 克拉索夫斯基椭球体偏心率平方
	 * <p>
	 * 标准值：0.00669342162296594323
	 * </p>
	 * <p>
	 * GCJ02 加密算法使用的椭球体参数。
	 * </p>
	 * <p>
	 * 注意：这是克拉索夫斯基椭球体参数，不是 WGS84 椭球体参数。
	 * </p>
	 *
	 * @since 1.1.0
	 */
	public static final double KRASOVSKY_EE = 0.00669342162296594323;

	/**
	 * 度符号(°)
	 * <p>用于表示经纬度的度单位</p>
	 *
	 * @since 1.0.0
	 * @deprecated 变量名之前写错了，请使用 {@link #DEGREE_CHAR} 代替
	 */
	@Deprecated(forRemoval = true, since = "1.1.0")
	public static final char RADIUS_CHAR = DEGREE_CHAR;
	/**
	 * 北方标识符(N)
	 * <p>用于表示北纬或向北方向</p>
	 *
	 * @since 1.0.0
	 * @deprecated 变量名之前写错了，请使用 {@link #NORTH_CHAR} 代替
	 */
	@Deprecated(forRemoval = true, since = "1.1.0")
	public static final char NORTH_DIRECTION = NORTH_CHAR;
	/**
	 * 中国实际最小纬度值(0.8293°)
	 * <p>表示中国最南端曾母暗沙的纬度</p>
	 *
	 * @since 1.0.0
	 * @deprecated 已经实现更精确的判断逻辑，此常量已不再需要
	 */
	@Deprecated(forRemoval = true, since = "1.1.0")
	public static final BigDecimal CHINA_MIN_LATITUDE = BigDecimal.valueOf(0.8293);
	/**
	 * 中国实际最大纬度值(55.8271°)
	 * <p>表示中国最北端漠河的纬度</p>
	 *
	 * @since 1.0.0
	 * @deprecated 已经实现更精确的判断逻辑，此常量已不再需要
	 */
	@Deprecated(forRemoval = true, since = "1.1.0")
	public static final BigDecimal CHINA_MAX_LATITUDE = BigDecimal.valueOf(55.8271);
	/**
	 * 中国实际最小经度值(72.004°)
	 * <p>表示中国最西端帕米尔高原的经度</p>
	 *
	 * @since 1.0.0
	 * @deprecated 已经实现更精确的判断逻辑，此常量已不再需要
	 */
	@Deprecated(forRemoval = true, since = "1.1.0")
	public static final BigDecimal CHINA_MIN_LONGITUDE = BigDecimal.valueOf(72.004);
	/**
	 * 中国实际最大经度值(137.8347°)
	 * <p>表示中国最东端黑龙江与乌苏里江交汇处的经度</p>
	 *
	 * @since 1.0.0
	 * @deprecated 已经实现更精确的判断逻辑，此常量已不再需要
	 */
	@Deprecated(forRemoval = true, since = "1.1.0")
	public static final BigDecimal CHINA_MAX_LONGITUDE = BigDecimal.valueOf(137.8347);

	/**
	 * 私有构造函数，防止实例化
	 */
	protected GeoConstants() {
	}

	/**
	 * 获取 WGS84 地理坐标参考系统
	 * <p>
	 * 通过静态内部类持有者模式延迟加载 WGS84 CRS 实例，
	 * 确保线程安全且避免重复创建。
	 * </p>
	 *
	 * @return WGS84 地理坐标参考系统实例，不会返回 null
	 * @since 1.1.0
	 */
	public static GeographicCRS getWGS84CRS() {
		return WGS84CRSHolder.INSTANCE;
	}

	/**
	 * 获取全局复用的 JTS {@link GeometryFactory} 单例
	 * <p>
	 * 通过静态内部类持有者模式延迟加载，线程安全，避免频繁创建工厂实例。
	 * </p>
	 *
	 * @return JTS GeometryFactory 实例，不会返回 null
	 * @since 1.1.0
	 */
	public static GeometryFactory getGeometryFactory() {
		return GeometryFactoryHolder.INSTANCE;
	}

	/**
	 * WGS84 CRS 持有者
	 * <p>
	 * 使用静态内部类实现延迟初始化，利用类加载机制保证线程安全。
	 * </p>
	 *
	 * @since 1.1.0
	 */
	private static class WGS84CRSHolder {
		private static final GeographicCRS INSTANCE = CommonCRS.WGS84.geographic();
	}

	/**
	 * JTS GeometryFactory 持有者
	 * <p>
	 * 使用静态内部类实现延迟初始化，利用类加载机制保证线程安全。
	 * </p>
	 *
	 * @since 1.1.0
	 */
	private static class GeometryFactoryHolder {
		private static final GeometryFactory INSTANCE = new GeometryFactory();
	}
}
