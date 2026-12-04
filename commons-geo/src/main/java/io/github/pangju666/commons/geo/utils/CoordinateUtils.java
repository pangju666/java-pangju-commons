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

package io.github.pangju666.commons.geo.utils;

import ch.obermuhlner.math.big.BigDecimalMath;
import io.github.pangju666.commons.geo.enums.EqualAreaCRSPreset;
import io.github.pangju666.commons.geo.lang.GeoConstants;
import io.github.pangju666.commons.geo.model.Coordinate;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Strings;
import org.gavaghan.geodesy.Ellipsoid;
import org.gavaghan.geodesy.GeodeticCalculator;
import org.gavaghan.geodesy.GlobalCoordinates;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.Collection;
import java.util.Objects;

/**
 * 地理坐标与几何运算工具类
 *
 * @author pangju666
 * @since 1.0.0
 * @deprecated 请使用 {@link GeoUtils} 和 {@link Coordinate} 代替
 */
@Deprecated(forRemoval = true, since = "2.1.0")
public class CoordinateUtils {
	/**
	 * 圆周率π
	 * <p>用于地理坐标计算的高精度π值，精度达小数点后22位</p>
	 *
	 * @since 1.0.0
	 */
	protected static final BigDecimal PI = BigDecimal.valueOf(3.1415926535897932384626);
	/**
	 * WGS84椭球体长半轴
	 * <p>单位：米，标准值：6378245.0</p>
	 *
	 * @since 1.0.0
	 */
	protected static final BigDecimal A = BigDecimal.valueOf(6378245.0);
	/**
	 * WGS84椭球体偏心率平方
	 * <p>标准值：0.00669342162296594323</p>
	 *
	 * @since 1.0.0
	 */
	protected static final BigDecimal EE = BigDecimal.valueOf(0.00669342162296594323);
	/**
	 * 度分秒格式模板
	 * <p>格式示例：116°23'29.34"E</p>
	 *
	 * @since 1.0.0
	 */
	protected static final String DMS_FORMAT = "%s" + GeoConstants.DEGREE_CHAR + "%s" +
		GeoConstants.MINUTE_CHAR + "%.2f" + GeoConstants.SECONDS_CHAR + "%c";
	/**
	 * 椭球大地线计算器
	 * <p>
	 * 基于 WGS84 椭球的测地线计算工具，用于获取两点间的椭球距离等几何量。
	 * 作为单例常量复用以避免不必要的对象创建；该类型不包含共享可变状态，复用是安全的。
	 * </p>
	 *
	 * @since 1.0.0
	 */
	protected static final GeodeticCalculator GEODETIC_CALCULATOR = new GeodeticCalculator();

	protected static final BigDecimal ZERO_ONE = BigDecimal.valueOf(0.1);
	protected static final BigDecimal ZERO_TWO = BigDecimal.valueOf(0.2);
	protected static final BigDecimal TWO = BigDecimal.valueOf(2);
	protected static final BigDecimal THREE = BigDecimal.valueOf(3);
	protected static final BigDecimal SIX = BigDecimal.valueOf(6);
	protected static final BigDecimal TWELVE = BigDecimal.valueOf(12);
	protected static final BigDecimal TWENTY = BigDecimal.valueOf(20);
	protected static final BigDecimal THIRTY = BigDecimal.valueOf(30);
	protected static final BigDecimal THIRTY_FIVE = BigDecimal.valueOf(35);
	protected static final BigDecimal FORTY = BigDecimal.valueOf(40);
	protected static final BigDecimal SIXTY = BigDecimal.valueOf(60);
	protected static final BigDecimal NEGATE_ONE_HUNDRED = BigDecimal.valueOf(-100);
	protected static final BigDecimal ONE_HUNDRED_AND_FIVE = BigDecimal.valueOf(105);
	protected static final BigDecimal ONE_HUNDRED_AND_FIFTY = BigDecimal.valueOf(150);
	protected static final BigDecimal ONE_HUNDRED_AND_SIXTY = BigDecimal.valueOf(160);
	protected static final BigDecimal ONE_HUNDRED_AND_EIGHTY = BigDecimal.valueOf(180);
	protected static final BigDecimal THREE_HUNDRED = BigDecimal.valueOf(300);
	protected static final BigDecimal THREE_HUNDRED_AND_TWENTY = BigDecimal.valueOf(320);
	protected static final BigDecimal THREE_THOUSAND_AND_SIX_HUNDRED = BigDecimal.valueOf(3600);

	protected CoordinateUtils() {
	}

	/**
	 * 将十进制纬度转换为度分秒格式
	 *
	 * @param coordinate 十进制纬度值，范围[-90, 90]
	 * @return 格式化字符串，示例：39°54'15.12"N
	 * @throws IllegalArgumentException 当坐标超出范围时抛出
	 * @deprecated 请使用{@link Coordinate#toLatitudeDMS()}代替
	 * @since 1.0.0
	 */
	@Deprecated(forRemoval = true, since = "2.1.0")
	public static String toLatitudeDMS(final BigDecimal coordinate) {
		if (Objects.isNull(coordinate)) {
			return null;
		}

		return new Coordinate(BigDecimal.TEN, coordinate).toLatitudeDMS();
	}

	/**
	 * 将十进制经度转换为度分秒格式
	 *
	 * @param coordinate 十进制经度值，范围[-180, 180]
	 * @return 格式化字符串，示例：116°23'29.34"E
	 * @throws IllegalArgumentException 当坐标超出范围时抛出
	 * @deprecated 请使用{@link Coordinate#toLongitudeDMS()}代替
	 * @since 1.0.0
	 */
	public static String toLongitudeDms(final BigDecimal coordinate) {
		if (Objects.isNull(coordinate)) {
			return null;
		}

		return new Coordinate(coordinate, BigDecimal.TEN).toLongitudeDMS();
	}

	/**
	 * 将度分秒格式经纬度转换为十进制度
	 *
	 * @param dms 度分秒格式字符串
	 * @return 十进制度数值，西经/南纬为负值
	 * @throws NumberFormatException 当格式不符合规范时抛出
	 * @deprecated 请使用{@link Coordinate#Coordinate(String, String)}代替
	 * @since 1.0.0
	 */
	public static BigDecimal fromDMS(final String dms) {
		if (StringUtils.isBlank(dms)) {
			return null;
		}

		if (Strings.CI.endsWithAny(dms, String.valueOf(GeoConstants.EAST_CHAR),
			String.valueOf(GeoConstants.WEST_CHAR))) {
			return new Coordinate(dms, "39°54'15.12\"N").longitude();
		} else if (Strings.CI.endsWithAny(dms, String.valueOf(GeoConstants.NORTH_CHAR),
			String.valueOf(GeoConstants.SOUTH_CHAR))) {
			return new Coordinate("116°23'29.34\"E", dms).latitude();
		} else {
			throw new IllegalArgumentException(String.format("度分秒字符串末位缺少有效方向符，应为 E/W/N/S 之一: \"%s\"", dms));
		}
	}

	/**
	 * GCJ-02坐标系转WGS-84坐标系
	 *
	 * @param coordinate GCJ-02坐标，必须满足：
	 *                   <ul>
	 *                     <li>非null</li>
	 *                     <li>中国境内坐标</li>
	 *                   </ul>
	 * @return WGS-84坐标系坐标，境外坐标直接返回原值
	 * @throws IllegalArgumentException 当参数为null时抛出
	 * @apiNote 转换精度约50-500米，无法完全还原原始WGS-84坐标
	 * @deprecated 请使用{@link Coordinate#toWGS84()}代替
	 * @since 1.0.0
	 */
	public static Coordinate GCJ02ToWGS84(final Coordinate coordinate) {
		if (Objects.isNull(coordinate)) {
			return null;
		}

		return coordinate.toWGS84();
	}

	/**
	 * WGS-84坐标系转GCJ-02坐标系
	 *
	 * @param coordinate WGS-84坐标，必须满足：
	 *                   <ul>
	 *                     <li>非null</li>
	 *                     <li>中国境内坐标</li>
	 *                   </ul>
	 * @return GCJ-02坐标系坐标，境外坐标直接返回原值
	 * @throws IllegalArgumentException 当参数为null时抛出
	 * @apiNote 中国境外坐标不做转换直接返回
	 * @deprecated 请使用{@link Coordinate#toGCJ02()}代替
	 * @since 1.0.0
	 */
	public static Coordinate WGS84ToGCJ02(final Coordinate coordinate) {
		if (Objects.isNull(coordinate)) {
			return null;
		}

		return coordinate.toGCJ02();
	}

	/**
	 * 计算两坐标间的大地线距离（单位：米）
	 *
	 * @param start 起点坐标（WGS84，经纬度），不可为 {@code null}
	 * @param end   终点坐标（WGS84，经纬度），不可为 {@code null}
	 * @return 距离（米）
	 * @throws IllegalArgumentException 如果 {@code start} 或 {@code end} 为 {@code null}
	 * @deprecated 请使用{@link GeoUtils#calculateDistance(Coordinate, Coordinate)}代替
	 * @since 1.0.0
	 */
	public static double calculateDistance(final Coordinate start, final Coordinate end) {
		return GeoUtils.calculateDistance(start, end).doubleValue();
	}

	/**
	 * 计算 WGS84 多边形的周长（单位：米）
	 *
	 * @param coordinates 多边形顶点列表，至少包含 3 个非空坐标点
	 * @return 周长（米），以 {@link MathContext#DECIMAL32} 精度返回
	 * @throws IllegalArgumentException 如果输入为空、有效点数不足（&lt;3）或包含 {@code null} 坐标
	 * @deprecated 请使用{@link GeoUtils#calculatePerimeter(Collection)}代替
	 * @since 1.0.0
	 */
	public static BigDecimal calculatePerimeter(final Collection<Coordinate> coordinates) {
		return GeoUtils.calculatePerimeter(coordinates);
	}

	/**
	 * 计算 WGS84 多边形的面积（单位：平方米）
	 *
	 * @param coordinates 多边形顶点列表，至少包含 3 个非空坐标点
	 * @return 面积（平方米），以 {@link MathContext#DECIMAL32} 精度返回，结果为非负数
	 * @throws IllegalArgumentException 如果输入为空、有效点数不足（&lt;3）或包含 {@code null} 坐标
	 * @deprecated 请使用{@link GeoUtils#calculateArea(Collection, EqualAreaCRSPreset)}代替
	 * @since 1.0.0
	 */
	public static BigDecimal calculateArea(final Collection<Coordinate> coordinates) {
		return GeoUtils.calculateArea(coordinates, EqualAreaCRSPreset.WORLD_MOLLWEIDE);
	}

	/**
	 * 判断给定点是否位于简单多边形内部或边界上（射线交叉法）
	 *
	 * @param point   待检测点（不可为 {@code null}）
	 * @param polygon 多边形顶点（至少 3 个非空点）
	 * @return 如果点在多边形内部或边上返回 {@code true}，否则返回 {@code false}
	 * @throws IllegalArgumentException 如果输入非法
	 * @deprecated 请使用{@link GeoUtils#isCoordinateInRegion(Coordinate, Collection)}代替
	 * @since 1.0.0
	 */
	public static boolean isPointInPolygon(final Coordinate point, final Collection<Coordinate> polygon) {
		return GeoUtils.isCoordinateInRegion(point, polygon);
	}

	/**
	 * 经度标准化（相对参考经度）
	 * <p>
	 * 将给定经度映射到以参考经度为中心的区间 [refLon - 180, refLon + 180)，
	 * 以避免跨越国际日期变更线时的坐标断裂问题，从而保证射线交叉法的正确性。
	 * </p>
	 *
	 * @param lon    原始经度（度）
	 * @param refLon 参考经度（度）
	 * @return 标准化后的经度（度）
	 * @since 1.0.0
	 */
	protected static double adjustLongitude(double lon, double refLon) {
		double delta = lon - refLon;
		if (delta > 180.0) {
			delta -= 360.0;
		} else if (delta <= -180.0) {
			delta += 360.0;
		}
		return refLon + delta;
	}

	/**
	 * 判断点是否位于线段上（包含端点）
	 * <p>
	 * 数值策略：
	 * <ul>
	 *   <li>使用叉积近似 0（|cross| ≤ 1e-9）判断共线</li>
	 *   <li>使用点乘与线段长度平方判断是否位于线段包围盒内</li>
	 * </ul>
	 * </p>
	 *
	 * @param px 测试点经度（标准化后的经度）
	 * @param py 测试点纬度
	 * @param x1 线段起点经度
	 * @param y1 线段起点纬度
	 * @param x2 线段终点经度
	 * @param y2 线段终点纬度
	 * @return 若点位于线段上（含端点）返回 {@code true}
	 * @since 1.0.0
	 */
	protected static boolean isPointOnSegment(double px, double py, double x1, double y1, double x2, double y2) {
		double dx = x2 - x1;
		double dy = y2 - y1;
		double squaredLen = dx * dx + dy * dy;
		if (squaredLen == 0) {
			return Math.abs(px - x1) <= 1e-12 && Math.abs(py - y1) <= 1e-12;
		}
		double cross = (py - y1) * (x2 - x1) - (px - x1) * (y2 - y1);
		if (Math.abs(cross) > 1e-9) {
			return false;
		}
		double dot = (px - x1) * (x2 - x1) + (py - y1) * (y2 - y1);
		if (dot < 0) {
			return false;
		}
		return dot <= squaredLen;
	}

	/**
	 * 计算 WGS84 球面近似下三角形面积（单位：平方米）
	 * <p>
	 * 方法说明：
	 * <ul>
	 *   <li>使用 {@link GeodeticCalculator} 计算三边的大地线距离（基于 WGS84 椭球）</li>
	 *   <li>将三边距离转换为球面弧度（以 WGS84 半长轴与半短轴的平均值作为半径）</li>
	 *   <li>利用 L’Huilier 公式计算球面角盈（spherical excess）</li>
	 *   <li>面积 = 角盈 × R²</li>
	 * </ul>
	 * 数值稳定性：若退化为近乎共线的三角形或角盈计算出现非正数，将返回 0。
	 * </p>
	 *
	 * @param a 顶点 A 的全球坐标（纬度、经度，单位：度）
	 * @param b 顶点 B 的全球坐标（纬度、经度，单位：度）
	 * @param c 顶点 C 的全球坐标（纬度、经度，单位：度）
	 * @return 三角形面积（平方米），以 {@link MathContext#DECIMAL32} 精度返回
	 * @since 1.0.0
	 */
	protected static BigDecimal calculateTriangleArea(GlobalCoordinates a, GlobalCoordinates b, GlobalCoordinates c) {
		// 计算三边的大地线距离（米）
		// 对边 A
		double distanceA = GEODETIC_CALCULATOR.calculateGeodeticCurve(Ellipsoid.WGS84, b, c).getEllipsoidalDistance();
		// 对边 B
		double distanceB = GEODETIC_CALCULATOR.calculateGeodeticCurve(Ellipsoid.WGS84, a, c).getEllipsoidalDistance();
		// 对边 C
		double distanceC = GEODETIC_CALCULATOR.calculateGeodeticCurve(Ellipsoid.WGS84, a, b).getEllipsoidalDistance();

		// 转换为球面弧度（使用平均曲率半径近似）
		// 注：严格椭球面积需复杂积分，此处用球面近似已足够（误差 < 0.1%）
		double R = (Ellipsoid.WGS84.getSemiMajorAxis() + Ellipsoid.WGS84.getSemiMinorAxis()) / 2.0;
		double aRad = distanceA / R;
		double bRad = distanceB / R;
		double cRad = distanceC / R;

		// 半周长
		double s = (aRad + bRad + cRad) / 2.0;

		// 防止数值不稳定（如退化三角形）
		if (s <= aRad || s <= bRad || s <= cRad || s <= 0) {
			return BigDecimal.ZERO;
		}

		// L’Huilier 公式计算球面角盈 E
		double tanESq = Math.tan(s / 2.0)
			* Math.tan((s - aRad) / 2.0)
			* Math.tan((s - bRad) / 2.0)
			* Math.tan((s - cRad) / 2.0);

		if (tanESq <= 0) {
			return BigDecimal.ZERO;
		}

		double E = 4.0 * Math.atan(Math.sqrt(tanESq)); // spherical excess in radians

		// 面积 = E * R^2
		double area = E * R * R;

		return BigDecimal.valueOf(area).round(MathContext.DECIMAL32);
	}

	/**
	 * 计算GCJ-02坐标系偏移量
	 * <p>
	 * 基于WGS84椭球体参数和中国区域加密算法，
	 * 计算给定坐标的经/纬度偏移量。
	 * </p>
	 *
	 * <h3>算法说明</h3>
	 * <ul>
	 *   <li>使用正弦函数叠加实现非线性偏移</li>
	 *   <li>考虑了椭球体曲率影响</li>
	 *   <li>105°E,35°N为基准偏移点</li>
	 * </ul>
	 *
	 * @param coordinate 原始坐标，必须满足：
	 *                   <ul>
	 *                     <li>非null</li>
	 *                     <li>中国境内坐标</li>
	 *                   </ul>
	 * @return 包含经/纬度偏移量的坐标对象
	 * @throws IllegalArgumentException 当参数为null时抛出
	 * @apiNote 算法参考公开的GCJ-02实现
	 * @since 1.0.0
	 */
	protected static Coordinate computeGcj02Delta(final Coordinate coordinate) {
		// latitude / 180.0 * PI
		BigDecimal radiusLatitude = coordinate.latitude().divide(ONE_HUNDRED_AND_EIGHTY, MathContext.DECIMAL32)
			.multiply(PI);
		// 1 - EE * (sin(radiusLatitude))²
		BigDecimal magic = BigDecimal.ONE.subtract(EE.multiply(BigDecimalMath.sin(
			radiusLatitude, MathContext.DECIMAL32).pow(2)));
		// sqrt(magic)
		BigDecimal sqrtMagic = magic.sqrt(MathContext.DECIMAL32);

		// (transformLat(longitude - 105.0, latitude - 35.0) * 180.0) / ((A * (1 - EE)) / (magic * sqrtMagic) * PI)
		BigDecimal deltaLatitude = transformLatitude(coordinate.longitude().subtract(ONE_HUNDRED_AND_FIVE),
			coordinate.latitude().subtract(THIRTY_FIVE)).multiply(ONE_HUNDRED_AND_EIGHTY)
			.divide(A.multiply(BigDecimal.ONE.subtract(EE))
				.divide(magic.multiply(sqrtMagic), MathContext.DECIMAL32)
				.multiply(PI), MathContext.DECIMAL32);

		// (transformLat(longitude - 105.0, latitude - 35.0) * 180.0) / (A / sqrtMagic * Math.cos(radLat) * PI)
		BigDecimal deltaLongitude = transformLongitude(coordinate.longitude().subtract(ONE_HUNDRED_AND_FIVE),
			coordinate.latitude().subtract(THIRTY_FIVE)).multiply(ONE_HUNDRED_AND_EIGHTY)
			.divide(A.divide(sqrtMagic, MathContext.DECIMAL32)
				.multiply(BigDecimalMath.cos(radiusLatitude, MathContext.DECIMAL32))
				.multiply(PI), MathContext.DECIMAL32);

		return new Coordinate(deltaLongitude, deltaLatitude);
	}

	/**
	 * 经度偏移变换计算
	 * <p>
	 * 实现GCJ-02加密算法中的经度偏移计算，
	 * 包含多个正弦波叠加的非线性变换。
	 * </p>
	 *
	 * <h3>计算公式</h3>
	 * <pre>
	 * deltaLng = 300 + lng + 2*lat + 0.1*lng² + 0.1*lng*lat
	 *          + 0.1√|lng| + 20sin(6πlng) + 20sin(2πlng)
	 *          + 40sin(πlng/3) + 160sin(πlng/12) + 320sin(πlng/30)
	 * </pre>
	 *
	 * @param longitude 经度偏移基数（已减105.0）
	 * @param latitude  纬度偏移基数（已减35.0）
	 * @return 计算出的经度偏移值
	 * @since 1.0.0
	 */
	protected static BigDecimal transformLongitude(final BigDecimal longitude, final BigDecimal latitude) {
		return longitude
			// + 300
			.add(THREE_HUNDRED)
			// + (2.0 * latitude)
			.add(latitude.multiply(TWO))
			// + (0.1 * longitude * longitude)
			.add(longitude.pow(2).multiply(ZERO_ONE))
			// + (0.1 * longitude * latitude)
			.add(longitude.multiply(ZERO_ONE).multiply(latitude))
			// + (0.1 * Math.sqrt(Math.abs(longitude)))
			.add(longitude.abs().sqrt(MathContext.DECIMAL32).multiply(ZERO_ONE))
			// ((20.0 * Math.sin(6.0 * longitude * PI) + 20.0 * Math.sin(2.0 * longitude * PI)) * 2.0 / 3.0)
			.add(BigDecimalMath
				.sin(longitude.multiply(SIX).multiply(PI),
					MathContext.DECIMAL32)
				.multiply(TWENTY)
				.add(BigDecimalMath.sin(longitude.multiply(TWO).multiply(PI),
					MathContext.DECIMAL32).multiply(TWENTY))
				.multiply(TWO)
				.divide(THREE, MathContext.DECIMAL32))
			// ((20.0 * Math.sin(longitude * PI) + 40.0 * Math.sin((lng / 3.0) * PI)) * 2.0 / 3.0)
			.add(BigDecimalMath
				.sin(longitude.multiply(PI), MathContext.DECIMAL32)
				.multiply(TWENTY)
				.add(BigDecimalMath
					.sin(longitude.divide(THREE, MathContext.DECIMAL32)
						.multiply(PI), MathContext.DECIMAL32)
					.multiply(FORTY))
				.multiply(TWO)
				.divide(THREE, MathContext.DECIMAL32))
			// ((150.0 * Math.sin((lng / 12.0) * PI) + // 300.0 * Math.sin((lng / 30.0) * PI)) * 2.0 / 3.0)
			.add(BigDecimalMath
				.sin(longitude.divide(TWELVE, MathContext.DECIMAL32).multiply(PI),
					MathContext.DECIMAL32)
				.multiply(ONE_HUNDRED_AND_FIFTY)
				.add(BigDecimalMath
					.sin(longitude.divide(THIRTY, MathContext.DECIMAL32).multiply(PI),
						MathContext.DECIMAL32)
					.multiply(THREE_HUNDRED))
				.multiply(TWO)
				.divide(THREE, MathContext.DECIMAL32));
	}

	/**
	 * 纬度偏移变换计算
	 * <p>
	 * 实现GCJ-02加密算法中的纬度偏移计算，
	 * 包含多个正弦波叠加的非线性变换。
	 * </p>
	 *
	 * <h3>计算公式</h3>
	 * <pre>
	 * deltaLat = -100 + 2*lng + 3*lat + 0.2*lat² + 0.1*lng*lat
	 *          + 0.2√|lng| + 20sin(6πlng) + 20sin(2πlng)
	 *          + 40sin(πlat/3) + 160sin(πlat/12) + 320sin(πlat/30)
	 * </pre>
	 *
	 * @param longitude 经度偏移基数（已减105.0）
	 * @param latitude  纬度偏移基数（已减35.0）
	 * @return 计算出的纬度偏移值
	 * @since 1.0.0
	 */
	protected static BigDecimal transformLatitude(final BigDecimal longitude, final BigDecimal latitude) {
		return longitude
			// * 2.0
			.multiply(TWO)
			// -100
			.add(NEGATE_ONE_HUNDRED)
			// + (latitude * 3.0)
			.add(latitude.multiply(THREE))
			// + (0.2 * latitude * latitude)
			.add(latitude.pow(2).multiply(ZERO_TWO))
			// + (0.1 * longitude * latitude)
			.add(longitude.multiply(ZERO_ONE).multiply(latitude))
			// + (0.2 * Math.sqrt(Math.abs(longitude)))
			.add(longitude.abs().sqrt(MathContext.DECIMAL32).multiply(ZERO_TWO))
			// + ((20.0 * Math.sin(6.0 * longitude * PI) + 20.0 * Math.sin(2.0 * longitude * PI)) * 2.0 / 3.0)
			.add(BigDecimalMath
				.sin(longitude.multiply(SIX).multiply(PI),
					MathContext.DECIMAL32)
				.multiply(TWENTY)
				.add(BigDecimalMath.sin(longitude.multiply(TWO).multiply(PI),
						MathContext.DECIMAL32)
					.multiply(TWENTY))
				.multiply(TWO)
				.divide(THREE, MathContext.DECIMAL32))
			// + ((20.0 * Math.sin(latitude * PI) + 40.0 * Math.sin(latitude / 3.0) * PI)) * 2.0 / 3.0)
			.add(BigDecimalMath.sin(latitude.multiply(PI), MathContext.DECIMAL32)
				.multiply(TWENTY)
				.add(BigDecimalMath
					.sin(latitude.divide(THREE, MathContext.DECIMAL32)
						.multiply(PI), MathContext.DECIMAL32)
					.multiply(FORTY))
				.multiply(TWO)
				.divide(THREE, MathContext.DECIMAL32))
			// ((160.0 * Math.sin((latitude / 12.0 * PI) + 320 * Math.sin(latitude * PI / 30.0)) * 2.0 / 3.0)
			.add(BigDecimalMath.sin(latitude.divide(TWELVE, MathContext.DECIMAL32)
						.multiply(PI),
					MathContext.DECIMAL32).multiply(ONE_HUNDRED_AND_SIXTY)
				.add(BigDecimalMath.sin(latitude.multiply(PI)
						.divide(THIRTY, MathContext.DECIMAL32),
					MathContext.DECIMAL32).multiply(THREE_HUNDRED_AND_TWENTY))
				.multiply(TWO)
				.divide(THREE, MathContext.DECIMAL32));
	}

	/**
	 * 将十进制坐标转换为度分秒格式
	 * <p>
	 * 内部实现十进制度到度分秒(DMS)格式的转换，
	 * 支持经度和纬度两种类型的格式化。
	 * </p>
	 *
	 * @param coordinate 十进制度数值
	 * @param latitude   坐标类型标记：
	 *                   <ul>
	 *                     <li>true - 纬度</li>
	 *                     <li>false - 经度</li>
	 *                   </ul>
	 * @return 格式化后的度分秒字符串
	 * @implNote 转换过程保留2位小数精度
	 * @since 1.0.0
	 */
	protected static String toDMS(BigDecimal coordinate, boolean latitude) {
		// 确保输入值为正数以方便计算
		boolean isNegative = coordinate.signum() < 0;
		BigDecimal absDecimalDegree = coordinate.abs();

		// 计算度、分和秒
		BigDecimal degrees = absDecimalDegree.setScale(0, RoundingMode.DOWN); // 取整得到度
		BigDecimal remaining = absDecimalDegree.subtract(degrees);            // 剩余的小数部分
		BigDecimal minutes = remaining.multiply(SIXTY).setScale(0, RoundingMode.DOWN); // 计算分
		BigDecimal seconds = remaining.multiply(SIXTY)
			.subtract(minutes)
			.multiply(SIXTY)
			.setScale(2, RoundingMode.HALF_UP); // 计算秒，保留两位小数

		// 判断方向
		char direction = isNegative ? (latitude ? GeoConstants.SOUTH_CHAR : GeoConstants.WEST_CHAR) :
			(latitude ? GeoConstants.NORTH_CHAR : GeoConstants.EAST_CHAR);

		// 格式化输出
		return String.format(DMS_FORMAT, degrees.toPlainString(), minutes.toPlainString(), seconds.doubleValue(), direction);
	}
}
