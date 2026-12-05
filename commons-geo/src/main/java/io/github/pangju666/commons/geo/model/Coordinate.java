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

package io.github.pangju666.commons.geo.model;

import io.github.pangju666.commons.geo.enums.CoordinateType;
import io.github.pangju666.commons.geo.lang.GeoConstants;
import io.github.pangju666.commons.geo.utils.GeoUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Validate;
import org.apache.commons.lang3.tuple.Pair;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.locationtech.jts.geom.Envelope;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.MultiPolygon;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.util.GeometryFixer;
import org.locationtech.jts.io.geojson.GeoJsonReader;
import org.locationtech.jts.operation.valid.IsValidOp;
import org.locationtech.jts.operation.valid.TopologyValidationError;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * 地理坐标模型类
 * <p>
 * 表示一个高精度地理坐标点，封装坐标校验、度分秒格式化、坐标系互转、境内外判断能力。
 * 使用 {@link BigDecimal} 存储经纬度，规避原生double浮点精度丢失，适配GIS、地图打点、GPS数据处理场景。
 * </p>
 *
 * <p>
 * 实现 {@link SpatialPoint}，可用于 {@link GeoUtils} 的空间聚合方法。
 * </p>
 *
 * <h3>核心特性</h3>
 * <table border="1">
 *   <tr><th>特性</th><th>说明</th></tr>
 *   <tr><td>不可变性</td><td>record天然不可变，线程安全，防止意外修改</td></tr>
 *   <tr><td>精度保障</td><td>BigDecimal存储，保留原始输入精度</td></tr>
 *   <tr><td>自动校验</td><td>构造时校验非空、经纬度合法范围</td></tr>
 *   <tr><td>格式转换</td><td>十进制度 ↔ 度分秒(DMS)展示格式</td></tr>
 *   <tr><td>坐标系统转换</td><td>WGS84 ↔ GCJ02；CGCS2000在本实现中等价于WGS84基准，仅标记类型，无椭球基准转换</td></tr>
 *   <tr><td>境内外判断</td><td>基于GCJ02边界GeoJSON平面多边形判断</td></tr>
 *   <tr><td>相等判断区分</td><td>{@link #equals(Object)}：精确BigDecimal等值对比；
 *   {@link GeoUtils#isSpatiallyEqual(Coordinate, Coordinate)}：
 *   带容差、处理±180°环绕的地理空间相等判断</td></tr>
 * </table>
 *
 * <h3>典型应用</h3>
 * <ul>
 *   <li>地图坐标点持久化存储</li>
 *   <li>GPS原始点位解析处理</li>
 *   <li>WGS84、GCJ02坐标系互相加解密</li>
 *   <li>地理围栏、点位境内外快速判定</li>
 *   <li>{@link GeoUtils} 网格/半径空间聚合</li>
 * </ul>
 *
 * <h3>重要限制</h3>
 * <ul>
 *   <li>CGCS2000：当前实现与WGS84不做大地基准转换，仅区分类型标记，测绘高精度基准转换需求不可直接依赖；</li>
 *   <li>GCJ02加解密：公开经典实现，仅用于互联网地图打点场景，测绘级成果不可依赖；</li>
 *   <li>境内外判断：JTS平面拓扑，跨±180°经线、靠近极点场景结果不可靠。</li>
 * </ul>
 *
 * @author pangju666
 * @see GeoConstants
 * @see CoordinateType
 * @since 1.0.0
 */
public class Coordinate implements SpatialPoint {
	/**
	 * 度分秒输出格式模板
	 * <p>
	 * 格式：度°分'秒"方向符
	 * </p>
	 * <p>
	 * 使用 %s 占位符接受 BigDecimal 的字符串表示，
	 * 秒部分保留原始精度，不使用浮点数占位符（如 %.2f）。
	 * </p>
	 *
	 * @since 1.1.0
	 */
	private static final String DMS_OUTPUT_FORMAT = "%s°%s'%s\"%s";
	/**
	 * 度分秒输出时秒部分允许的最大小数位数
	 * <p>
	 * 秒的小数位数与地面分辨率对应关系：
	 * </p>
	 * <table border="1">
	 *   <caption>秒的小数位数与地面分辨率对应关系</caption>
	 *   <tr><th>位数</th><th>分辨率</th><th>典型场景</th></tr>
	 *   <tr><td>0</td><td>约 31 米</td><td>粗定位、地图标注</td></tr>
	 *   <tr><td>2</td><td>约 31 厘米</td><td>默认值，界面展示与报表</td></tr>
	 *   <tr><td>4</td><td>约 3 毫米</td><td>常规测绘成图</td></tr>
	 *   <tr><td>6</td><td>约 0.3 毫米</td><td>高精度控制网成果</td></tr>
	 *   <tr><td>9</td><td>约 0.3 微米</td><td>本上限，已超出任何民用坐标源的有效精度</td></tr>
	 * </table>
	 *
	 * @see #DEFAULT_SECONDS_FRACTION_DIGITS
	 * @since 1.1.0
	 */
	private static final int MAX_SECONDS_FRACTION_DIGITS = 9;
	/**
	 * 度分秒输出时秒部分默认保留的小数位数
	 * <p>
	 * 2 位小数对应约 31 厘米的地面分辨率。
	 * </p>
	 *
	 * @see #MAX_SECONDS_FRACTION_DIGITS
	 * @since 1.1.0
	 */
	private static final int DEFAULT_SECONDS_FRACTION_DIGITS = 2;
	/**
	 * 度分秒补零判断常量：10
	 * <p>分、秒整数部分小于 10 时补前导零，保证输出定宽；<b>度不会补前导零</b></p>
	 *
	 * @since 1.1.0
	 */
	private static final BigDecimal TEN = new BigDecimal("10");

	/**
	 * 数学计算上下文
	 * <p>
	 * 精度：34位有效数字
	 * 舍入模式：HALF_EVEN（银行家舍入法）
	 * </p>
	 *
	 * @since 1.1.0
	 */
	private static final MathContext MATH_CONTEXT = new MathContext(34, RoundingMode.HALF_EVEN);
	/**
	 * 度分秒转换常量：60
	 * <p>用于度到分、分到秒的转换计算</p>
	 *
	 * @since 1.1.0
	 */
	private static final BigDecimal SIXTY = new BigDecimal("60");
	/**
	 * 度分秒转换常量：3600
	 * <p>用于度到秒的转换计算（60 × 60）</p>
	 *
	 * @since 1.1.0
	 */
	private static final BigDecimal SECONDS_PER_DEGREE = new BigDecimal("3600");

	/**
	 * GCJ02 反算 WGS84 的最大迭代次数
	 * <p>
	 * 反算采用不动点迭代：{@code wgs = gcj - delta(wgs)}。
	 * </p>
	 *
	 * @see #INVERSE_CONVERGENCE_TOLERANCE
	 * @see #inverseToWGS84()
	 * @since 1.1.0
	 */
	private static final int MAX_INVERSE_ITERATIONS = 5;
	/**
	 * GCJ02 反算迭代的收敛阈值（单位：度）
	 * <p>
	 * 1E-10 度约合 1.1 厘米（纬度方向 1 度 ≈ 111.32 千米）。
	 * 相邻两次迭代的坐标变化量小于该值即视为收敛并提前退出。
	 * </p>
	 *
	 * @see #MAX_INVERSE_ITERATIONS
	 * @since 1.1.0
	 */
	private static final BigDecimal INVERSE_CONVERGENCE_TOLERANCE = new BigDecimal("1E-10");

	/**
	 * 默认容差，单位：度(GCJ‑02经纬度角度)，约等于1.1米
	 * <p>
	 * 用于 {@link #isOutOfChina(double)} 方法的默认容差值。
	 * 当点到中国边界的距离小于此容差时，视为在边界范围内（境内）。
	 * </p>
	 *
	 * @since 1.1.0
	 */
	private static final double DEFAULT_CHINA_BOUNDARY_TOLERANCE_DEG = 1e-5;
	/**
	 * 中国边界多边形的加载锁
	 * <p>
	 * 用于保护 {@link #CHINA_GCJ02_MULTI_POLYGON} 的懒加载过程，
	 * 避免多线程环境下重复加载。
	 * </p>
	 *
	 * @since 1.1.0
	 */
	private static final Object CHINA_GCJ02_MULTI_POLYGON_LOCK = new Object();
	/**
	 * 中国 GCJ02 坐标系下的多边形边界（懒加载）
	 * <p>
	 * 从 classpath 中的 china.geojson 文件加载，平面JTS几何，用于 {@link #isOutOfChina(double)}。
	 * 使用双重检查锁确保线程安全。
	 * </p>
	 *
	 * @since 1.1.0
	 */
	private static MultiPolygon CHINA_GCJ02_MULTI_POLYGON;

	/**
	 * 经度值，范围：[-180, 180]
	 */
	private final BigDecimal longitude;
	/**
	 * 纬度值，范围：[-90, 90]
	 */
	private final BigDecimal latitude;
	/**
	 * 坐标系类型，参考 {@link CoordinateType}
	 */
	private final CoordinateType type;

	/**
	 * 紧凑构造方法（record规范构造器）
	 * <p>
	 * 创建坐标实例并进行严格验证：
	 * <ul>
	 *   <li>参数非空检查</li>
	 *   <li>经度范围：[-180, 180]</li>
	 *   <li>纬度范围：[-90, 90]</li>
	 * </ul>
	 * <p>同时完成枚举别名归一化：WGS_84 → WGS84，GCJ_02 → GCJ02，消除旧枚举分支。</p>
	 *
	 * @param longitude 经度值，必须满足：
	 *                  <ul>
	 *                    <li>非null</li>
	 *                    <li>在有效范围内</li>
	 *                  </ul>
	 * @param latitude  纬度值，必须满足：
	 *                  <ul>
	 *                    <li>非null</li>
	 *                    <li>在有效范围内</li>
	 *                  </ul>
	 * @param type      坐标系类型，必须非null
	 * @throws IllegalArgumentException 当参数不符合要求时抛出
	 * @since 1.0.0
	 */
	public Coordinate(BigDecimal longitude, BigDecimal latitude, CoordinateType type) {
		Validate.notNull(longitude, "longitude 不可为null");
		Validate.notNull(latitude, "latitude 不可为null");
		Validate.notNull(type, "type 不可为null");
		Validate.inclusiveBetween(GeoConstants.MIN_LONGITUDE, GeoConstants.MAX_LONGITUDE,
			longitude.doubleValue(), "longitude 取值范围：[" + GeoConstants.MIN_LONGITUDE + ", " +
				GeoConstants.MAX_LONGITUDE + "]");
		Validate.inclusiveBetween(GeoConstants.MIN_LATITUDE, GeoConstants.MAX_LATITUDE,
			latitude.doubleValue(), "latitude 取值范围：[" + GeoConstants.MIN_LATITUDE + ", " +
				GeoConstants.MAX_LATITUDE + "]");

		this.longitude = longitude;
		this.latitude = latitude;

		// 兼容废弃枚举值，保持坐标系类型一致
		if (type == CoordinateType.WGS_84) {
			this.type = CoordinateType.WGS84;
		} else if (type == CoordinateType.GCJ_02) {
			this.type = CoordinateType.GCJ02;
		} else {
			this.type = type;
		}
	}

	/**
	 * 十进制坐标构造方法（默认 WGS84坐标系）
	 * <p>
	 * 使用 {@link BigDecimal} 创建坐标实例，默认使用 WGS84 坐标系。
	 * 调用紧凑构造方法进行参数验证。
	 * </p>
	 *
	 * @param longitude 经度值，范围：[-180, 180]
	 * @param latitude  纬度值，范围：[-90, 90]
	 * @throws IllegalArgumentException 当参数为null或超出范围时抛出
	 * @since 1.1.0
	 */
	public Coordinate(BigDecimal longitude, BigDecimal latitude) {
		this(longitude, latitude, CoordinateType.WGS84);
	}

	/**
	 * 双精度坐标构造方法（默认 WGS84坐标系）
	 * <p>
	 * 将 double 类型坐标转换为 {@link BigDecimal} 后创建实例，默认使用 WGS84 坐标系。
	 * 适用于从 GPS 设备等获取的原始坐标数据。
	 * </p>
	 *
	 * @param longitude 经度（十进制度数），范围：[-180, 180]，示例：116.404
	 * @param latitude  纬度（十进制度数），范围：[-90, 90]，示例：39.915
	 * @throws IllegalArgumentException 当坐标超出范围时抛出
	 * @since 1.0.0
	 */
	public Coordinate(double longitude, double latitude) {
		this(longitude, latitude, CoordinateType.WGS84);
	}

	/**
	 * 双精度坐标构造方法（指定坐标系）
	 * <p>
	 * 将 double 类型坐标转换为 {@link BigDecimal} 后创建实例，指定坐标类型。
	 * 会先检查 double 值是否为有限数值（非 NaN 或 Infinite）。
	 * </p>
	 *
	 * @param longitude 经度（十进制度数），范围：[-180, 180]
	 * @param latitude  纬度（十进制度数），范围：[-90, 90]
	 * @param type      坐标系类型，不能为 null
	 * @throws IllegalArgumentException 当 type 为 null、坐标超出范围或坐标值为 NaN/Infinite 时抛出
	 * @see CoordinateType
	 * @since 1.1.0
	 */
	public Coordinate(double longitude, double latitude, CoordinateType type) {
		this(checkFinite(longitude, "longitude"),
			checkFinite(latitude, "latitude"), type);
	}

	/**
	 * 度分秒格式构造方法（默认 WGS84坐标系）
	 * <p>
	 * 解析度分秒(DMS)格式字符串创建坐标实例，默认使用 WGS84 坐标系。
	 * 支持标准格式如：116°23'29.34"E。
	 * </p>
	 *
	 * <h3>输入要求</h3>
	 * <ul>
	 *   <li>必须包含度、分、秒三段分隔符与末位方向符，如：116°23'29.34"E</li>
	 *   <li>方向符为 E（东经）、W（西经）、N（北纬）、S（南纬），大小写均可</li>
	 * </ul>
	 *
	 * @param longitudeDMS 经度字符串，示例：116°23'29.34"E
	 * @param latitudeDMS  纬度字符串，示例：39°54'15.12"N
	 * @throws IllegalArgumentException 当格式不符合规范或为空时抛出
	 * @since 1.0.0
	 */
	public Coordinate(String longitudeDMS, String latitudeDMS) {
		this(longitudeDMS, latitudeDMS, CoordinateType.WGS84);
	}

	/**
	 * 度分秒格式构造方法（指定坐标系）
	 * <p>
	 * 解析度分秒(DMS)格式字符串创建坐标实例，指定坐标类型。
	 * 支持标准格式如：116°23'29.34"E。
	 * </p>
	 *
	 * <h3>输入要求</h3>
	 * <ul>
	 *   <li>必须包含度、分、秒三段分隔符与末位方向符，如：116°23'29.34"E</li>
	 *   <li>方向符为 E（东经）、W（西经）、N（北纬）、S（南纬），大小写均可</li>
	 * </ul>
	 *
	 * @param longitudeDMS 经度字符串，示例：116°23'29.34"E
	 * @param latitudeDMS  纬度字符串，示例：39°54'15.12"N
	 * @param type         坐标系类型，不能为 null
	 * @throws IllegalArgumentException 当格式不符合规范、为空或类型为null时抛出
	 * @see CoordinateType
	 * @since 1.1.0
	 */
	public Coordinate(String longitudeDMS, String latitudeDMS, CoordinateType type) {
		this(fromDMS(longitudeDMS), fromDMS(latitudeDMS), type);
	}

	/**
	 * 解析度分秒格式字符串为十进制度数
	 *
	 * <h3>处理逻辑</h3>
	 * <ul>
	 *   <li>度、分、秒三段取绝对值，符号统一由末位方向符决定（忽略数值中的负号）</li>
	 *   <li>分与秒必须小于 60，否则抛出异常（避免静默产生偏移整数度的错误坐标）</li>
	 * </ul>
	 *
	 * <h3>计算公式</h3>
	 * <pre>
	 * 十进制度数 = 度 + 分/60 + 秒/3600
	 * 如果方向为 W 或 S，则取负值
	 * </pre>
	 *
	 * @param dms 度分秒格式字符串，如：116°23'29.34"E
	 * @return 十进制度数
	 * @throws IllegalArgumentException 当字符串为空、缺少分隔符或方向符、
	 *                                  方向符非 E/W/N/S、或数值段不小于60时抛出
	 * @since 1.1.0
	 */
	private static BigDecimal fromDMS(final String dms) {
		if (StringUtils.isBlank(dms)) {
			throw new IllegalArgumentException("度分秒字符串为空，无法解析为经纬度");
		}

		final BigDecimal coordinate;
		try {
			int degreeIndex = dms.indexOf(GeoConstants.DEGREE_CHAR);
			int minuteIndex = dms.indexOf(GeoConstants.MINUTE_CHAR, Math.max(degreeIndex, 0));
			int secondsIndex = dms.indexOf(GeoConstants.SECONDS_CHAR, Math.max(minuteIndex, 0));

			BigDecimal degreeNumber = new BigDecimal(dms.substring(0, degreeIndex)).abs();
			BigDecimal minuteNumber = new BigDecimal(dms.substring(degreeIndex + 1, minuteIndex)).abs();
			BigDecimal secondsNumber = new BigDecimal(dms.substring(minuteIndex + 1, secondsIndex)).abs();

			validateFractionSegment("分", minuteNumber, dms);
			validateFractionSegment("秒", secondsNumber, dms);

			coordinate = degreeNumber.add(minuteNumber.divide(SIXTY, MATH_CONTEXT))
				.add(secondsNumber.divide(SECONDS_PER_DEGREE, MATH_CONTEXT));
		} catch (StringIndexOutOfBoundsException | NumberFormatException e) {
			throw new IllegalArgumentException(String.format("无效的度分秒格式经纬度: \"%s\"", dms), e);
		}

		char direction = Character.toUpperCase(dms.charAt(dms.length() - 1));
		switch (direction) {
			case GeoConstants.WEST_CHAR:
			case GeoConstants.SOUTH_CHAR:
				return coordinate.negate();
			case GeoConstants.EAST_CHAR:
			case GeoConstants.NORTH_CHAR:
				return coordinate;
			default:
				throw new IllegalArgumentException(String.format("度分秒字符串末位缺少有效方向符，应为 E/W/N/S 之一: \"%s\"", dms));
		}
	}

	/**
	 * 校验度分秒的分段数值是否落在合法区间
	 *
	 * @param name  段名称，用于异常信息（"分" / "秒"）
	 * @param value 该段的绝对值数值
	 * @param dms   原始度分秒字符串，用于异常信息回显
	 * @throws IllegalArgumentException 当 {@code value} 不小于 60 时抛出
	 * @since 1.1.0
	 */
	private static void validateFractionSegment(final String name, final BigDecimal value, final String dms) {
		if (value.compareTo(SIXTY) >= 0) {
			throw new IllegalArgumentException(
				String.format("度分秒的%s必须小于60，实际值: %s，原始串: \"%s\"", name, value.toPlainString(), dms));
		}
	}

	/**
	 * 校验 double 值是否为有限数值
	 * <p>
	 * 检查 double 值是否为 NaN 或 Infinite，如果是则抛出异常。
	 * </p>
	 *
	 * @param value 待校验的 double 值
	 * @param name  参数名称，用于异常信息
	 * @return 转换后的 BigDecimal 值
	 * @throws IllegalArgumentException 当值为 NaN 或 Infinite 时抛出
	 * @since 1.1.0
	 */
	private static BigDecimal checkFinite(final double value, final String name) {
		if (!Double.isFinite(value)) {
			throw new IllegalArgumentException(name + " 必须是有限数值，当前值：" + value);
		}
		return java.math.BigDecimal.valueOf(value);
	}

	/**
	 * 从 classpath 加载中国边境数据
	 * <p>
	 * 从 classpath 根目录的 china.geojson 文件加载中国边境多边形数据（GCJ02 坐标系，平面JTS几何）。
	 * </p>
	 *
	 * <h3>加载流程</h3>
	 * <ul>
	 *   <li>从 classpath 读取 /china.geojson 文件</li>
	 *   <li>使用 {@link JSONParser} 解析 GeoJSON 格式</li>
	 *   <li>提取第一个 feature 的 geometry 对象</li>
	 *   <li>使用 JTS {@link GeoJsonReader} 将其转换为 JTS {@link Geometry}</li>
	 *   <li>验证几何体拓扑有效性，如果无效则使用 {@link GeometryFixer} 自动修复</li>
	 *   <li>返回 {@link MultiPolygon} 对象</li>
	 * </ul>
	 *
	 * @return 中国边境的多边形对象（GCJ02 坐标系）
	 * @throws IllegalStateException 当文件不存在、解析失败或几何体转换失败时抛出
	 * @since 1.1.0
	 */
	private static MultiPolygon loadChinaBoundary() {
		try (InputStream inputStream = Coordinate.class.getResourceAsStream("/china.geojson")) {
			if (Objects.isNull(inputStream)) {
				throw new IllegalStateException("读取中国边境数据失败，classpath缺失china.geojson");
			}
			try (Reader reader = new InputStreamReader(inputStream)) {
				JSONParser parser = new JSONParser();
				JSONObject root = (JSONObject) parser.parse(reader);
				JSONObject firstFeature = (JSONObject) ((org.json.simple.JSONArray) root.get("features")).get(0);
				JSONObject geometryJSON = (JSONObject) firstFeature.get("geometry");
				GeoJsonReader geoJsonReader = new GeoJsonReader();
				Geometry chinaGeometry = geoJsonReader.read(geometryJSON.toJSONString());
				IsValidOp validOp = new IsValidOp(chinaGeometry);
				TopologyValidationError error = validOp.getValidationError();
				if (error != null) {
					chinaGeometry = GeometryFixer.fix(chinaGeometry);
				}
				return (MultiPolygon) chinaGeometry;
			} catch (Exception e) {
				throw new IllegalStateException("解析中国边境数据失败", e);
			}
		} catch (IOException e) {
			throw new IllegalStateException("读取 china.geojson 文件失败", e);
		}
	}

	/**
	 * 将分或秒补齐为两位整数
	 * <p>
	 * 分、秒整数部分取值范围是 [0, 60)，个位数时补前导零；度不补零。
	 * </p>
	 *
	 * @param value 分或秒的数值，已含小数位标度
	 * @return 定宽后的字符串表示
	 * @since 1.1.0
	 */
	private String padToTwoDigits(final BigDecimal value) {
		String text = value.toPlainString();
		return value.compareTo(TEN) < 0 ? '0' + text : text;
	}

	/**
	 * 将十进制坐标转换为度分秒格式
	 * <p>
	 * 转换过程：度向下截断取整，剩余小数逐级乘以 60 得到分与秒；
	 * 秒按 {@code fractionDigits} 位四舍五入，并处理 60 进位。
	 * </p>
	 *
	 * @param value          十进制度数值，符号不影响输出（方向由 {@code direction} 表达）
	 * @param direction      方向标识符（E/W/N/S）
	 * @param fractionDigits 秒部分保留的小数位数，取值范围 [0, {@value #MAX_SECONDS_FRACTION_DIGITS}]
	 * @return 格式化后的度分秒字符串，如 {@code 116°23'29.34"E}
	 * @throws IllegalArgumentException 当 {@code fractionDigits} 超出允许范围时抛出
	 * @since 1.1.0
	 */
	private String toDMS(BigDecimal value, char direction, int fractionDigits) {
		Validate.inclusiveBetween(0, MAX_SECONDS_FRACTION_DIGITS, fractionDigits,
			"秒的小数位数必须在 0 到 " + MAX_SECONDS_FRACTION_DIGITS + " 之间，当前值：" + fractionDigits);

		BigDecimal absDecimalDegree = value.abs();
		BigDecimal degrees = absDecimalDegree.setScale(0, RoundingMode.DOWN);
		BigDecimal minutesValue = absDecimalDegree.subtract(degrees).multiply(SIXTY);
		BigDecimal minutes = minutesValue.setScale(0, RoundingMode.DOWN);
		BigDecimal seconds = minutesValue.subtract(minutes)
			.multiply(SIXTY)
			.setScale(fractionDigits, RoundingMode.HALF_UP);

		if (seconds.compareTo(SIXTY) >= 0) {
			seconds = seconds.subtract(SIXTY);
			minutes = minutes.add(BigDecimal.ONE);
		}
		if (minutes.compareTo(SIXTY) >= 0) {
			minutes = minutes.subtract(SIXTY);
			degrees = degrees.add(BigDecimal.ONE);
		}

		return String.format(DMS_OUTPUT_FORMAT, degrees.toPlainString(), padToTwoDigits(minutes),
			padToTwoDigits(seconds), direction);
	}

	/**
	 * 判断坐标是否在中国境外（使用默认容差）
	 * <p>
	 * 内部自动将当前坐标转换为 GCJ02，再基于GCJ02平面边界多边形判断。
	 * 使用默认容差 {@value #DEFAULT_CHINA_BOUNDARY_TOLERANCE_DEG}（约1.1米）。
	 * </p>
	 * <p>平面拓扑判定，跨±180°经线、靠近极点场景结果不可靠。</p>
	 *
	 * @return true 表示境外（距离边界超出容差），false 表示境内或边界容差范围内
	 * @since 1.1.0
	 */
	public boolean isOutOfChina() {
		return isOutOfChina(DEFAULT_CHINA_BOUNDARY_TOLERANCE_DEG);
	}

	/**
	 * 判断坐标是否在中国境外（使用自定义容差）
	 * <p>
	 * 内部自动将当前坐标转换为 GCJ02，再基于GCJ02平面边界多边形判断。
	 * </p>
	 * <p>平面拓扑判定，跨±180°经线、靠近极点场景结果不可靠。</p>
	 *
	 * @param toleranceDegree 容差值（单位：度），例如 1e-5 约等于 1.1 米
	 * @return true 表示境外（距离边界超出容差），false 表示境内或边界容差范围内
	 * @since 1.1.0
	 */
	public boolean isOutOfChina(double toleranceDegree) {
		synchronized (CHINA_GCJ02_MULTI_POLYGON_LOCK) {
			if (CHINA_GCJ02_MULTI_POLYGON == null) {
				CHINA_GCJ02_MULTI_POLYGON = loadChinaBoundary();
			}
		}

		double gcj02Lon;
		double gcj02Lat;
		if (type == CoordinateType.GCJ02) {
			gcj02Lon = longitude.doubleValue();
			gcj02Lat = latitude.doubleValue();
		} else {
			Pair<BigDecimal, BigDecimal> deltaCoordinate = computeGcj02Delta();
			gcj02Lon = longitude.add(deltaCoordinate.getLeft()).doubleValue();
			gcj02Lat = latitude.add(deltaCoordinate.getRight()).doubleValue();
		}

		Envelope env = CHINA_GCJ02_MULTI_POLYGON.getEnvelopeInternal();
		Envelope expandedEnv = new Envelope(env.getMinX() - toleranceDegree, env.getMaxX() + toleranceDegree,
			env.getMinY() - toleranceDegree, env.getMaxY() + toleranceDegree);
		if (!expandedEnv.intersects(gcj02Lon, gcj02Lat)) {
			return true;
		}

		Point point = GeoConstants.getGeometryFactory().createPoint(
			new org.locationtech.jts.geom.Coordinate(gcj02Lon, gcj02Lat));
		boolean pointNearOrInside = CHINA_GCJ02_MULTI_POLYGON.isWithinDistance(point, toleranceDegree);
		return !pointNearOrInside;
	}

	/**
	 * 转换为 GCJ02 坐标系
	 * <p>
	 * 将当前坐标转换为 GCJ02坐标系：
	 * <ul>
	 *   <li>当前为 WGS84/CGCS2000：境内执行GCJ02火星加密；境外直接返回原值标记GCJ02</li>
	 *   <li>当前为 GCJ02：直接返回等价新实例</li>
	 * </ul>
	 * </p>
	 * <h3>精度说明</h3>
	 * <p>GCJ02加密为公开经典实现，仅适用于互联网地图打点场景，测绘级高精度成果不可依赖。</p>
	 *
	 * @return 转换后的 GCJ02 坐标实例
	 * @see CoordinateType
	 * @since 1.1.0
	 */
	public Coordinate toGCJ02() {
		switch (type) {
			case WGS84:
			case CGCS2000:
				if (isOutOfChina()) {
					return new Coordinate(longitude, latitude, CoordinateType.GCJ02);
				} else {
					Pair<BigDecimal, BigDecimal> deltaCoordinate = computeGcj02Delta();
					return new Coordinate(longitude.add(deltaCoordinate.getLeft()),
						latitude.add(deltaCoordinate.getRight()), CoordinateType.GCJ02);
				}
			case GCJ02:
				return new Coordinate(longitude, latitude, CoordinateType.GCJ02);
			case WGS_84:
			case GCJ_02:
			default:
				throw new IllegalStateException("归一化后不应到达: " + type);
		}
	}

	/**
	 * 转换为 WGS84 坐标系
	 * <p>
	 * 将当前坐标转换为 WGS84坐标系：
	 * <ul>
	 *   <li>当前为 WGS84/CGCS2000：直接返回等价新实例</li>
	 *   <li>当前为 GCJ02：境内迭代解密还原WGS84；境外直接返回原值标记WGS84</li>
	 * </ul>
	 * </p>
	 * <h3>精度说明</h3>
	 * <p>GCJ02解密为公开经典不动点迭代实现，仅适用于互联网地图打点场景，测绘级高精度成果不可依赖。</p>
	 *
	 * @return 转换后的 WGS84 坐标实例
	 * @see CoordinateType
	 * @since 1.1.0
	 */
	public Coordinate toWGS84() {
		switch (type) {
			case WGS84:
			case CGCS2000:
				return new Coordinate(longitude, latitude, CoordinateType.WGS84);
			case GCJ02:
				if (isOutOfChina()) {
					return new Coordinate(longitude, latitude, CoordinateType.WGS84);
				} else {
					Pair<BigDecimal, BigDecimal> wgs84 = inverseToWGS84();
					return new Coordinate(wgs84.getLeft(), wgs84.getRight(), CoordinateType.WGS84);
				}
			case WGS_84:
			case GCJ_02:
			default:
				throw new IllegalStateException("归一化后不应到达: " + type);
		}
	}

	/**
	 * 转换为 CGCS2000 坐标系
	 * <p>
	 * <ul>
	 *   <li>当前为 WGS84/CGCS2000：直接返回等价新实例；本实现不做椭球基准转换，仅变更类型标记</li>
	 *   <li>当前为 GCJ02：境内解密得到WGS84结果，标记为CGCS2000；境外直接原值标记CGCS2000</li>
	 * </ul>
	 * </p>
	 * <h3>精度说明</h3>
	 * <p>GCJ02解密为公开经典实现；<b>注意：本类不实现专业CGCS2000 ↔ WGS84大地基准转换</b>，测绘场景请勿直接使用。</p>
	 *
	 * @return 转换后的 CGCS2000 坐标实例
	 * @see CoordinateType
	 * @since 1.1.0
	 */
	public Coordinate toCGCS2000() {
		switch (type) {
			case WGS84:
			case CGCS2000:
				return new Coordinate(longitude, latitude, CoordinateType.CGCS2000);
			case GCJ02:
				if (isOutOfChina()) {
					return new Coordinate(longitude, latitude, CoordinateType.CGCS2000);
				} else {
					Pair<BigDecimal, BigDecimal> cgcs2000 = inverseToWGS84();
					return new Coordinate(cgcs2000.getLeft(), cgcs2000.getRight(), CoordinateType.CGCS2000);
				}
			case WGS_84:
			case GCJ_02:
			default:
				throw new IllegalStateException("归一化后不应到达: " + type);
		}
	}

	/**
	 * 将经度转换为度分秒格式
	 * <p>
	 * 转换结果包含方向标识符（E 东经 / W 西经）。
	 * </p>
	 * <p>分、秒整数部分不足10时前置补零；度不补前导零。</p>
	 *
	 * @return 格式化后的经度字符串，如：116°23'29.34"E
	 * @since 1.1.0
	 */
	public String toLongitudeDMS() {
		return toLongitudeDMS(DEFAULT_SECONDS_FRACTION_DIGITS);
	}

	/**
	 * 将经度转换为度分秒格式（自定义秒的小数位数）
	 * <p>
	 * 转换结果包含方向标识符（E 东经 / W 西经）。
	 * </p>
	 * <p>分、秒整数部分不足10时前置补零；度不补前导零。</p>
	 *
	 * @param secondsFractionDigits 秒部分保留的小数位数，取值范围 [0, 9]
	 * @return 格式化后的经度字符串，如：116°23'29.34"E
	 * @throws IllegalArgumentException 当 secondsFractionDigits 超出范围时抛出
	 * @since 1.1.0
	 */
	public String toLongitudeDMS(int secondsFractionDigits) {
		return toDMS(longitude, longitude.signum() < 0 ? GeoConstants.WEST_CHAR : GeoConstants.EAST_CHAR,
			secondsFractionDigits);
	}

	/**
	 * 将纬度转换为度分秒格式
	 * <p>
	 * 转换结果包含方向标识符（N 北纬 / S 南纬）。
	 * </p>
	 * <p>分、秒整数部分不足10时前置补零；度不补前导零。</p>
	 *
	 * @return 格式化后的纬度字符串，如：39°54'15.12"N
	 * @since 1.1.0
	 */
	public String toLatitudeDMS() {
		return toLatitudeDMS(DEFAULT_SECONDS_FRACTION_DIGITS);
	}

	/**
	 * 将纬度转换为度分秒格式（自定义秒的小数位数）
	 * <p>
	 * 转换结果包含方向标识符（N 北纬 / S 南纬）。
	 * </p>
	 * <p>分、秒整数部分不足10时前置补零；度不补前导零。</p>
	 *
	 * @param secondsFractionDigits 秒部分保留的小数位数，取值范围 [0, 9]
	 * @return 格式化后的纬度字符串，如：39°54'15.12"N
	 * @throws IllegalArgumentException 当 secondsFractionDigits 超出范围时抛出
	 * @since 1.1.0
	 */
	public String toLatitudeDMS(int secondsFractionDigits) {
		return toDMS(latitude, latitude.signum() < 0 ? GeoConstants.SOUTH_CHAR : GeoConstants.NORTH_CHAR,
			secondsFractionDigits);
	}

	/**
	 * 计算GCJ02坐标系偏移量
	 * <p>
	 * 基于克拉索夫斯基椭球体参数和国内GCJ02加密算法计算经纬度偏移量。
	 * </p>
	 *
	 * <h3>计算公式</h3>
	 * <pre>
	 * radLat = lat / 180 * π
	 * sinLat = sin(radLat)
	 * magic = 1 - EE * sinLat²
	 * sqrtMagic = √magic
	 *
	 * dLat = transformLat(lng-105, lat-35) * 180 / (A*(1-EE)/(magic*sqrtMagic) * π)
	 * dLng = transformLng(lng-105, lat-35) * 180 / (A/sqrtMagic * cos(radLat) * π)
	 * </pre>
	 *
	 * @return 经纬度偏移量（左为经度偏移，右为纬度偏移）
	 * @apiNote 算法参考公开GCJ02经典实现
	 * @since 1.1.0
	 */
	private Pair<BigDecimal, BigDecimal> computeGcj02Delta() {
		return computeDeltaAt(longitude, latitude);
	}

	/**
	 * 计算指定坐标点处的GCJ02坐标系偏移量
	 * <p>
	 * 与 {@link #computeGcj02Delta()} 算法一致，区别在于接收任意坐标作为输入。
	 * 专供 {@link #inverseToWGS84()} 在迭代过程反复调用，用于在迭代预估坐标上取偏移。
	 * </p>
	 *
	 * @param lng 经度值
	 * @param lat 纬度值
	 * @return 经纬度偏移量（左为经度偏移，右为纬度偏移）
	 * @see #computeGcj02Delta()
	 * @see #inverseToWGS84()
	 * @since 1.1.0
	 */
	private Pair<BigDecimal, BigDecimal> computeDeltaAt(final BigDecimal lng, final BigDecimal lat) {
		final double lngValue = lng.doubleValue();
		final double latValue = lat.doubleValue();

		// radLat = lat / 180.0 * PI
		double radLat = latValue / 180.0 * Math.PI;
		// magic = 1 - EE * sin(radLat)^2
		double sinLat = Math.sin(radLat);
		double magic = 1 - GeoConstants.KRASOVSKY_EE * sinLat * sinLat;
		// sqrtMagic = sqrt(magic)
		double sqrtMagic = Math.sqrt(magic);

		// dLat = transformLat(lng-105, lat-35) * 180 / (A*(1-EE)/(magic*sqrtMagic) * PI)
		double dLat = transformLatitude(lngValue - 105.0, latValue - 35.0) * 180.0
			/ (GeoConstants.KRASOVSKY_A * (1 - GeoConstants.KRASOVSKY_EE) / (magic * sqrtMagic) * Math.PI);

		// dLng = transformLng(lng-105, lat-35) * 180 / (A/sqrtMagic * cos(radLat) * PI)
		double dLng = transformLongitude(lngValue - 105.0, latValue - 35.0) * 180.0
			/ (GeoConstants.KRASOVSKY_A / sqrtMagic * Math.cos(radLat) * Math.PI);

		return Pair.of(BigDecimal.valueOf(dLng), BigDecimal.valueOf(dLat));
	}

	/**
	 * 由 GCJ02 坐标迭代反算 WGS84 坐标
	 * <p>
	 * GCJ02加偏是非线性函数，无解析逆公式，采用不动点迭代逼近。
	 * 迭代公式：{@code w(n+1) = gcj - delta(w(n))}，初值使用GCJ02本身。
	 * </p>
	 * <p>相邻两次迭代变化量小于 {@link #INVERSE_CONVERGENCE_TOLERANCE} 提前退出，或达到最大迭代次数强制退出。</p>
	 *
	 * @return WGS84 坐标（左为经度，右为纬度）
	 * @see #MAX_INVERSE_ITERATIONS
	 * @see #INVERSE_CONVERGENCE_TOLERANCE
	 * @see #computeDeltaAt(BigDecimal, BigDecimal)
	 * @since 1.1.0
	 */
	private Pair<BigDecimal, BigDecimal> inverseToWGS84() {
		BigDecimal lng = longitude;
		BigDecimal lat = latitude;

		for (int i = 0; i < MAX_INVERSE_ITERATIONS; i++) {
			Pair<BigDecimal, BigDecimal> delta = computeDeltaAt(lng, lat);
			BigDecimal nextLng = longitude.subtract(delta.getLeft());
			BigDecimal nextLat = latitude.subtract(delta.getRight());

			boolean converged = nextLng.subtract(lng).abs().compareTo(INVERSE_CONVERGENCE_TOLERANCE) <= 0
				&& nextLat.subtract(lat).abs().compareTo(INVERSE_CONVERGENCE_TOLERANCE) <= 0;

			lng = nextLng;
			lat = nextLat;
			if (converged) {
				break;
			}
		}

		return Pair.of(lng, lat);
	}

	/**
	 * 经度偏移变换计算
	 * <p>
	 * 实现GCJ02加密算法中的经度偏移计算。
	 * </p>
	 *
	 * <h3>计算公式</h3>
	 * <pre>
	 * ret = 300 + lng + 2*lat + 0.1*lng² + 0.1*lng*lat + 0.1√|lng|
	 * ret += (20sin(6πlng) + 20sin(2πlng)) * 2/3
	 * ret += (20sin(πlng) + 40sin(πlng/3)) * 2/3
	 * ret += (150sin(πlng/12) + 300sin(πlng/30)) * 2/3
	 * </pre>
	 *
	 * @param offsetLng 经度偏移基数（已减105.0）
	 * @param offsetLat 纬度偏移基数（已减35.0）
	 * @return 计算出的经度偏移值
	 * @since 1.1.0
	 */
	private double transformLongitude(final double offsetLng, final double offsetLat) {
		double ret = 300.0 + offsetLng + 2.0 * offsetLat + 0.1 * offsetLng * offsetLng
			+ 0.1 * offsetLng * offsetLat + 0.1 * Math.sqrt(Math.abs(offsetLng));
		ret += (20.0 * Math.sin(6.0 * offsetLng * Math.PI)
			+ 20.0 * Math.sin(2.0 * offsetLng * Math.PI)) * 2.0 / 3.0;
		ret += (20.0 * Math.sin(offsetLng * Math.PI)
			+ 40.0 * Math.sin(offsetLng / 3.0 * Math.PI)) * 2.0 / 3.0;
		ret += (150.0 * Math.sin(offsetLng / 12.0 * Math.PI)
			+ 300.0 * Math.sin(offsetLng / 30.0 * Math.PI)) * 2.0 / 3.0;
		return ret;
	}

	/**
	 * 纬度偏移变换计算
	 * <p>
	 * 实现GCJ02加密算法中的纬度偏移计算。
	 * </p>
	 *
	 * <h3>计算公式</h3>
	 * <pre>
	 * ret = -100 + 2*lng + 3*lat + 0.2*lat² + 0.1*lng*lat + 0.2√|lng|
	 * ret += (20sin(6πlng) + 20sin(2πlng)) * 2/3
	 * ret += (20sin(πlng) + 40sin(πlng/3)) * 2/3
	 * ret += (160sin(πlng/12) + 320sin(πlng/30)) * 2/3
	 * </pre>
	 *
	 * @param offsetLng 经度偏移基数（已减105.0）
	 * @param offsetLat 纬度偏移基数（已减35.0）
	 * @return 计算出的纬度偏移值
	 * @since 1.1.0
	 */
	private double transformLatitude(final double offsetLng, final double offsetLat) {
		double ret = -100.0 + 2.0 * offsetLng + 3.0 * offsetLat + 0.2 * offsetLat * offsetLat
			+ 0.1 * offsetLng * offsetLat + 0.2 * Math.sqrt(Math.abs(offsetLng));
		ret += (20.0 * Math.sin(6.0 * offsetLng * Math.PI)
			+ 20.0 * Math.sin(2.0 * offsetLng * Math.PI)) * 2.0 / 3.0;
		ret += (20.0 * Math.sin(offsetLng * Math.PI)
			+ 40.0 * Math.sin(offsetLng / 3.0 * Math.PI)) * 2.0 / 3.0;
		ret += (160.0 * Math.sin(offsetLng / 12.0 * Math.PI)
			+ 320.0 * Math.sin(offsetLng / 30.0 * Math.PI)) * 2.0 / 3.0;
		return ret;
	}

	/**
	 * 度分秒格式输出（使用默认秒小数精度）
	 * <p>
	 * 面向<strong>人工展示</strong>场景，如界面坐标气泡、报表单元格。
	 * 格式示例：{@code 116°23'29.34"E,39°54'15.12"N}，输出附带方位标识 E/W、N/S。
	 * </p>
	 * <p>
	 * 秒采用默认精度量化，存在舍入损失，无法反解还原原始坐标；
	 * 需要排查或还原坐标时请改用 {@link #toString()}。
	 * </p>
	 * <p>
	 * <strong>自动补0规则：</strong>分、秒整数部分固定2位，不足前置补0；
	 * 度按原值输出，小于10时前置补0，如 05°03'02.34"E。
	 * </p>
	 *
	 * @return 带方位标识、不含坐标系类型的度分秒字符串
	 * @see #toDMSString(int)
	 * @since 1.1.0
	 */
	public String toDMSString() {
		return toDMSString(DEFAULT_SECONDS_FRACTION_DIGITS);
	}

	/**
	 * 度分秒格式输出（自定义秒的小数位数）
	 * <p>
	 * 面向<strong>人工展示</strong>场景，如界面坐标气泡、报表单元格。
	 * 格式示例：{@code 116°23'29.34"E,39°54'15.12"N}
	 * </p>
	 * <p>
	 * 秒保留指定位数的小数，该输出经过舍入，无法反解为原始精度；
	 * 需要排查或还原坐标时请改用 {@link #toString()}。
	 * </p>
	 * <p>
	 * <strong>自动补0规则：</strong>分、秒整数部分固定2位，不足前置补0；度按原值输出，小于10时补前导0，如 05°03'02.34"E。
	 * 输出附带方位标识 E/W、N/S。
	 * </p>
	 *
	 * @param secondsFractionDigits 秒部分保留的小数位数，取值范围 [0, 9]
	 * @return 带方位标识、不含坐标系类型的度分秒字符串
	 * @throws IllegalArgumentException 当 secondsFractionDigits 超出范围时抛出
	 * @since 1.1.0
	 */
	public String toDMSString(int secondsFractionDigits) {
		return toLongitudeDMS(secondsFractionDigits) + "," + toLatitudeDMS(secondsFractionDigits);
	}

	/**
	 * 完整坐标字符串（含坐标系类型与原始精度）
	 * <p>
	 * 面向<strong>日志与诊断</strong>场景，如问题排查、断言失败输出，不用于前端展示。
	 * 格式示例：{@code Coordinate[116.391466,39.906889,WGS84]}，顺序：经度,纬度,坐标系。
	 * </p>
	 * <p>
	 * 采用 {@link BigDecimal#toPlainString()} 输出，保留原始标度，不做舍入量化；
	 * 坐标系类型取自 {@link CoordinateType}，同一坐标系输出唯一规范名称，可用于坐标复现。
	 * </p>
	 *
	 * @return 含经度、纬度、坐标系类型，保留原始精度的调试字符串
	 */
	@Override
	public String toString() {
		return "Coordinate[" + longitude.toPlainString() + "," + latitude.toPlainString() + "," + type + "]";
	}

	/**
	 * 判断两个坐标实例是否相等
	 *
	 * <p>
	 * 比较条件：坐标类型相同、经度数值相等、纬度数值相等。
	 * 使用 {@link BigDecimal#compareTo(BigDecimal)} 比较，忽略 BigDecimal 内部标度差异，只比对数值。
	 * </p>
	 *
	 * @param o 要比较的实例
	 * @return true 表示坐标数值与坐标系一致；false 表示不相等
	 */
	@Override
	public boolean equals(Object o) {
		if (!(o instanceof Coordinate)) {
			return false;
		}

		Coordinate that = (Coordinate) o;
		return type == that.type
			&& latitude.compareTo(that.latitude) == 0
			&& longitude.compareTo(that.longitude) == 0;
	}

	/**
	 * 计算坐标实例的哈希值
	 *
	 * <p>
	 * 基于经度、纬度（去除末尾零标度）和坐标类型计算哈希值，
	 * 和 {@link #equals(Object)} 保持契约一致：数值相等的坐标哈希相同。
	 * </p>
	 *
	 * @return 哈希值
	 */
	@Override
	public int hashCode() {
		return Objects.hash(longitude.stripTrailingZeros(), latitude.stripTrailingZeros(), type);
	}

	/**
	 * 获取经度
	 *
	 * @return 经度，十进制度，范围 [-180, 180]
	 * @see SpatialPoint#getLongitude()
	 */
	@Override
	public BigDecimal getLongitude() {
		return longitude;
	}

	/**
	 * 获取纬度
	 *
	 * @return 纬度，十进制度，范围 [-90, 90]
	 * @see SpatialPoint#getLatitude()
	 */
	@Override
	public BigDecimal getLatitude() {
		return latitude;
	}

	/**
	 * 获取坐标系类型
	 *
	 * @return 当前坐标所属坐标系
	 * @see SpatialPoint#getType()
	 * @see CoordinateType
	 */
	@Override
	public CoordinateType getType() {
		return type;
	}
}
