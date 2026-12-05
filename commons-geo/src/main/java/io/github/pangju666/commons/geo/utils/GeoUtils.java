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

import io.github.pangju666.commons.geo.enums.CoordinateType;
import io.github.pangju666.commons.geo.enums.EqualAreaCRSPreset;
import io.github.pangju666.commons.geo.lang.GeoConstants;
import io.github.pangju666.commons.geo.model.ClusterResult;
import io.github.pangju666.commons.geo.model.Coordinate;
import io.github.pangju666.commons.geo.model.SpatialPoint;
import org.apache.commons.lang3.Validate;
import org.apache.sis.geometry.DirectPosition2D;
import org.apache.sis.referencing.CRS;
import org.apache.sis.referencing.GeodeticCalculator;
import org.locationtech.jts.geom.*;
import org.locationtech.jts.geom.util.GeometryFixer;
import org.locationtech.jts.index.strtree.STRtree;
import org.locationtech.jts.operation.valid.IsValidOp;
import org.opengis.referencing.crs.CoordinateReferenceSystem;
import org.opengis.referencing.operation.MathTransform;
import org.opengis.referencing.operation.TransformException;
import org.opengis.util.FactoryException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 地理坐标与几何运算工具类
 * <p>
 * 提供基于 WGS84 椭球的大地线距离、周长、面积计算，以及点在多边形内判定、点位空间聚合。
 * 关键计算结果使用 {@link BigDecimal} 保障数值稳定性。
 * </p>
 *
 * <h3>核心功能</h3>
 * <table border="1">
 *   <tr><th>功能类别</th><th>方法</th><th>说明</th></tr>
 *   <tr><td>距离/周长</td><td>calculateDistance/calculatePerimeter</td><td>WGS84 椭球大地线（GeodeticCalculator）</td></tr>
 *   <tr><td>面积计算</td><td>calculateArea</td><td>投影到等积平面坐标系后使用 JTS 计算</td></tr>
 *   <tr><td>点内判定</td><td>isCoordinateInRegion</td><td>WGS84坐标系下JTS平面拓扑查询</td></tr>
 *   <tr><td>坐标聚合</td><td>clusterByGrid/clusterByRadius</td><td>网格聚合 / 半径球面距离聚合；
 *       支持原生 {@link Coordinate} 以及任意实现 {@link SpatialPoint} 的类型直接聚合</td></tr>
 * </table>
 *
 * <h3>算法策略</h3>
 * <ul>
 *   <li>距离/周长：使用 {@link GeodeticCalculator} 基于 WGS84 椭球计算大地线；精度更高，适合正式距离测算</li>
 *   <li>球面大圆距离：使用 atan2 稳定大圆公式，仅用于坐标聚合半径过滤，简化球面模型；<strong>非椭球大地线</strong></li>
 *   <li>面积：投影到等积平面坐标系后使用 JTS {@link Polygon}</li>
 *   <li>点内判定：在 WGS84 经纬度上使用 JTS {@link Polygon#contains} <b>平面拓扑</b>，不是球面拓扑</li>
 *   <li>网格聚合：按经纬度度数分网格，同网格取算术质心；不自动做坐标转换</li>
 *   <li>半径聚合：大圆距离过滤 + {@link STRtree} 空间索引；<strong>仅单层邻域匹配，不支持连通传递聚类</strong></li>
 * </ul>
 *
 * <h3>输入规范</h3>
 * <ul>
 *   <li>坐标系区分：距离、周长、面积、点面判定会自动转为 WGS84；
 *       <strong>clusterByGrid / clusterByRadius 不执行坐标系转换，调用方必须保证所有输入点位属于同一坐标系</strong>，经纬度单位为"度"</li>
 *   <li>多边形：至少 3 个非空顶点，会自动闭合（首尾不相等时添加首点）</li>
 *   <li>拓扑修复：{@link #isCoordinateInRegion}、{@link #calculateArea} 在构建多边形时会自动修复拓扑错误；其余方法不做拓扑修复</li>
 *   <li>限制提醒：WGS84平面拓扑判定、网格聚合均不适合跨 ±180°经线、靠近极点场景，该类场景结果不可靠</li>
 *   <li>聚合质心：算术平均，不是球面质心；跨±180°经线聚合结果异常</li>
 * </ul>
 *
 * @author pangju666
 * @see GeoConstants
 * @see Coordinate
 * @see SpatialPoint
 * @see EqualAreaCRSPreset
 * @since 2.1.0
 */
public class GeoUtils {
	/**
	 * 默认网格大小：0.01度（中纬度约1公里，纬度越高网格代表距离越小）
	 *
	 * @since 2.1.0
	 */
	public static final double DEFAULT_GRID_SIZE = 0.01;

	/**
	 * 空间相等判断容差（单位：度）
	 *
	 * @since 2.1.0
	 */
	private static final double TOLERANCE = 1e-9;
	/**
	 * 完整圆周角度（度）
	 *
	 * @since 2.1.0
	 */
	private static final double FULL_CIRCLE_DEGREES = 360.0;

	/**
	 * 质心经纬度保留小数位数
	 *
	 * @since 2.1.0
	 */
	private static final int CENTROID_SCALE = 8;
	/**
	 * 纬度余弦下限，防止极点附近 cos(lat) 趋于 0 导致经度偏移量溢出
	 *
	 * @since 2.1.0
	 */
	private static final double MIN_COS_LATITUDE = 1e-9;

	protected GeoUtils() {
	}

	/**
	 * 判断两个坐标在空间上是否相等
	 * <p>
	 * 将坐标转换为 WGS84 坐标系后比较经纬度是否在容差范围内。
	 * 考虑经度在 ±180° 边界的情况，当经度差为 360° 时也视为相等。
	 * </p>
	 *
	 * @param p1 第一个坐标
	 * @param p2 第二个坐标
	 * @return true 表示空间上相等，false 表示不相等
	 * @since 2.1.0
	 */
	public static boolean isSpatiallyEqual(final Coordinate p1, final Coordinate p2) {
		if (Objects.isNull(p1) || Objects.isNull(p2)) {
			return false;
		}

		Coordinate wgs84P1 = p1.toWGS84();
		Coordinate wgs84P2 = p2.toWGS84();

		double latDiff = Math.abs(wgs84P1.latitude().doubleValue() - wgs84P2.latitude().doubleValue());
		if (latDiff > TOLERANCE) {
			return false;
		}

		double lon1 = wgs84P1.longitude().doubleValue();
		double lon2 = wgs84P2.longitude().doubleValue();
		double lonDiff = Math.abs(lon1 - lon2);

		return lonDiff <= TOLERANCE || Math.abs(lonDiff - FULL_CIRCLE_DEGREES) <= TOLERANCE;
	}

	/**
	 * 判断坐标是否在区域内
	 * <p>
	 * 在 WGS84 坐标系下使用 JTS {@link Polygon#contains} 平面拓扑判断点是否在多边形内。
	 * 坐标会自动转换为 WGS84 坐标系，如果区域顶点首尾不相等会自动闭合。
	 * </p>
	 * <p>
	 * <b>注意：为平面拓扑判定，并非球面算法；多边形跨±180°经线、靠近极点场景结果不可靠。</b>
	 * </p>
	 *
	 * @param coordinate     待判断的坐标
	 * @param regionVertices 区域顶点集合，至少需要 3 个有效顶点
	 * @return true 表示在区域内，false 表示不在区域内
	 * @throws IllegalArgumentException 当参数为 null 或区域顶点少于 3 个时抛出
	 * @since 2.1.0
	 */
	public static boolean isCoordinateInRegion(final Coordinate coordinate, final Collection<Coordinate> regionVertices) {
		Validate.notNull(coordinate, "coordinate 不可为null");
		Validate.notEmpty(regionVertices, "regionVertices 不可为空");

		List<Coordinate> wgs84Vertices = toClosedWgs84Vertices(regionVertices,
			"区域至少需要 3 个有效顶点，但只有：");
		Coordinate wgs84Point = coordinate.toWGS84();

		org.locationtech.jts.geom.Coordinate[] jtsCoordinates = wgs84Vertices.stream()
			.map(c -> new org.locationtech.jts.geom.Coordinate(c.longitude().doubleValue(),
				c.latitude().doubleValue()))
			.toArray(org.locationtech.jts.geom.Coordinate[]::new);

		Polygon polygon = buildFixedPolygon(jtsCoordinates);
		Point point = GeoConstants.getGeometryFactory().createPoint(new org.locationtech.jts.geom.Coordinate(
			wgs84Point.longitude().doubleValue(),
			wgs84Point.latitude().doubleValue()
		));
		return polygon.contains(point);
	}

	/**
	 * 计算两点间的大地线距离
	 * <p>
	 * 使用 WGS84 椭球模型计算两点之间的椭球距离（大地线距离）。
	 * 坐标会自动转换为 WGS84 坐标系进行计算。
	 * </p>
	 *
	 * @param start 起点坐标
	 * @param end   终点坐标
	 * @return 两点间的大地线距离（米）
	 * @throws IllegalArgumentException 当参数为 null 时抛出
	 * @since 2.1.0
	 */
	public static BigDecimal calculateDistance(final Coordinate start, final Coordinate end) {
		Validate.notNull(start, "start 不可为null");
		Validate.notNull(end, "end 不可为null");

		Coordinate wgs84Start = start.toWGS84();
		Coordinate wgs84End = end.toWGS84();

		GeodeticCalculator calculator = GeodeticCalculator.create(GeoConstants.getWGS84CRS());
		calculator.setStartPoint(new DirectPosition2D(GeoConstants.getWGS84CRS(),
			wgs84Start.latitude().doubleValue(), wgs84Start.longitude().doubleValue()));
		calculator.setEndPoint(new DirectPosition2D(GeoConstants.getWGS84CRS(),
			wgs84End.latitude().doubleValue(), wgs84End.longitude().doubleValue()));

		return BigDecimal.valueOf(calculator.getGeodesicDistance());
	}

	/**
	 * 计算多边形的周长
	 * <p>
	 * 计算由坐标集合构成的多边形的周长，逐段累加大地线距离。
	 * 坐标会自动转换为 WGS84 坐标系，如果首尾坐标不相等会自动闭合。
	 * </p>
	 *
	 * @param coordinates 坐标集合，至少需要 3 个有效坐标
	 * @return 多边形的周长（米）
	 * @throws IllegalArgumentException 当坐标集合为空或有效坐标少于 3 个时抛出
	 * @since 2.1.0
	 */
	public static BigDecimal calculatePerimeter(final Collection<Coordinate> coordinates) {
		Validate.notEmpty(coordinates, "coordinates 不可为空");

		List<Coordinate> wgs84Coordinates = toClosedWgs84Vertices(
			coordinates, "至少需要 3 个有效坐标才能计算周长，但只有：");

		BigDecimal totalDistance = BigDecimal.ZERO;
		for (int i = 0; i < wgs84Coordinates.size() - 1; i++) {
			Coordinate p1 = wgs84Coordinates.get(i);
			Coordinate p2 = wgs84Coordinates.get(i + 1);
			totalDistance = totalDistance.add(calculateDistance(p1, p2));
		}
		return totalDistance;
	}

	/**
	 * 计算多边形的面积（使用等积投影坐标系预设）
	 * <p>
	 * 将坐标投影到指定的平面坐标系后计算多边形面积。
	 * 坐标会自动转换为 WGS84 坐标系，如果首尾坐标不相等会自动闭合。
	 * </p>
	 * <p>
	 * <b>注意：输入坐标不能超出该预设投影的地理有效范围，超出将抛出异常。</b>
	 * </p>
	 *
	 * @param coordinates 坐标集合，至少需要 3 个有效坐标
	 * @param preset      预设的等积投影坐标系
	 * @return 多边形的面积（平方米）
	 * @throws IllegalArgumentException 当坐标集合为空、有效坐标少于 3 个、preset 为 null、坐标超出投影有效范围或投影运算失败时抛出
	 * @see EqualAreaCRSPreset
	 * @since 2.1.0
	 */
	public static BigDecimal calculateArea(final Collection<Coordinate> coordinates, final EqualAreaCRSPreset preset) {
		Validate.notEmpty(coordinates, "coordinates 不可为空");
		Validate.notNull(preset, "preset 不可为 null");

		List<Coordinate> wgs84Coordinates = toClosedWgs84Vertices(coordinates,
			"至少需要 3 个有效坐标才能计算面积，但只有：");
		MathTransform transform = preset.wgs84ToCRSTransform();

		return calculateArea(wgs84Coordinates, transform, (coordinate, srcPosition) -> {
			srcPosition[0] = coordinate.longitude().doubleValue();
			srcPosition[1] = coordinate.latitude().doubleValue();
		});
	}

	/**
	 * 计算多边形的面积（使用自定义投影坐标系）
	 * <p>
	 * 将坐标投影到指定的平面坐标系后计算多边形面积。
	 * 坐标会自动转换为 WGS84 坐标系，如果首尾坐标不相等会自动闭合。
	 * </p>
	 * <p>
	 * <b>注意：传入的 projectionCrs 必须是平面投影坐标系（单位米）；禁止传入地理经纬度CRS（例如WGS84），否则面积单位为平方度，结果完全错误。</b>
	 * </p>
	 *
	 * @param coordinates   坐标集合，至少需要 3 个有效坐标
	 * @param projectionCrs 目标平面投影坐标系，输出单位必须为米
	 * @return 多边形的面积（平方米）
	 * @throws IllegalArgumentException 当坐标集合为空、有效坐标少于 3 个、projectionCrs 为 null、坐标超出投影有效范围或投影运算失败时抛出
	 * @throws FactoryException         构建WGS84到目标CRS变换失败时抛出
	 * @see org.opengis.referencing.crs.CoordinateReferenceSystem
	 * @since 2.1.0
	 */
	public static BigDecimal calculateArea(final Collection<Coordinate> coordinates,
										   final CoordinateReferenceSystem projectionCrs) throws FactoryException {
		Validate.notEmpty(coordinates, "coordinates 不可为空");
		Validate.notNull(projectionCrs, "projectionCrs 不可为 null");

		List<Coordinate> wgs84Coordinates = toClosedWgs84Vertices(coordinates,
			"至少需要 3 个有效坐标才能计算面积，但只有：");
		MathTransform transform = CRS.findOperation(GeoConstants.getWGS84CRS(), projectionCrs,
			null).getMathTransform();

		return calculateArea(wgs84Coordinates, transform, (coordinate, srcPosition) -> {
			srcPosition[0] = coordinate.latitude().doubleValue();
			srcPosition[1] = coordinate.longitude().doubleValue();
		});
	}

	/**
	 * 计算多边形的面积（内部实现）
	 * <p>
	 * 将WGS84坐标经过transform变换为平面米坐标，再使用JTS {@link org.locationtech.jts.geom.Polygon} 计算多边形面积。
	 * </p>
	 * <ul>
	 * <li>wgs84Coordinates：已经完成WGS84转换、顶点闭合；</li>
	 * <li>transform：坐标变换，输出必须为平面米单位；</li>
	 * <li>fillSourceArray：回调函数，负责把{@link Coordinate}按transform期望的输入顺序填充到srcPosition数组；</li>
	 * </ul>
	 *
	 * @param wgs84Coordinates 已经转换为WGS84、完成闭合的坐标顶点列表
	 * @param transform        坐标变换对象，输出平面坐标单位必须为米
	 * @param fillSourceArray  回调：将Coordinate填充到输入double[]数组，适配当前transform输入轴序
	 * @return 多边形的面积（平方米）
	 * @since 2.1.0
	 */
	private static BigDecimal calculateArea(final List<Coordinate> wgs84Coordinates, final MathTransform transform,
											final BiConsumer<Coordinate, double[]> fillSourceArray) {
		org.locationtech.jts.geom.Coordinate[] positions = new org.locationtech.jts.geom.Coordinate[wgs84Coordinates.size()];
		for (int i = 0; i < wgs84Coordinates.size(); i++) {
			Coordinate coordinate = wgs84Coordinates.get(i);

			double[] srcPosition = new double[2];
			fillSourceArray.accept(coordinate, srcPosition);

			double[] targetPosition = new double[2];
			try {
				transform.transform(srcPosition, 0, targetPosition, 0, 1);
				if (Double.isNaN(targetPosition[0]) || Double.isNaN(targetPosition[1])) {
					throw new IllegalArgumentException("坐标投影结果为 NaN，可能超出投影范围：" + coordinate);
				}
			} catch (TransformException e) {
				throw new IllegalArgumentException("坐标投影失败，坐标：" + coordinate, e);
			}
			positions[i] = new org.locationtech.jts.geom.Coordinate(targetPosition[0], targetPosition[1]);
		}

		Polygon polygon = buildFixedPolygon(positions);
		return BigDecimal.valueOf(Math.abs(polygon.getArea()));
	}

	/**
	 * 基于网格的坐标聚合（使用默认网格大小）
	 * <p>
	 * 将经纬度按默认网格大小（{@value DEFAULT_GRID_SIZE}度）划分网格，
	 * 同网格内的点归并成一个代表点。适合海量点降采样、地图打点聚合。
	 * </p>
	 *
	 * @param coordinates 待聚合的坐标集合
	 * @return 聚合结果列表，每个元素含一个代表点及其包含的原始点
	 * @throws IllegalArgumentException 当坐标集合为空时抛出
	 * @since 2.1.0
	 */
	public static List<ClusterResult<Coordinate>> clusterByGrid(final Collection<Coordinate> coordinates) {
		return clusterByGrid(coordinates, DEFAULT_GRID_SIZE);
	}

	/**
	 * 基于网格的坐标聚合（使用默认网格大小，泛型版本）
	 * <p>
	 * 将经纬度按默认网格大小（{@value DEFAULT_GRID_SIZE}度）划分网格，
	 * 同网格内的点归并成一个代表点。适合海量点降采样、地图打点聚合。
	 * </p>
	 *
	 * @param spatialPoints   待聚合的点集合，元素需要实现 {@link SpatialPoint}
	 * @param centroidMapper  映射函数：将计算出的质心 {@link Coordinate} 转换为目标类型T
	 * @param <T>             点位类型，继承 {@link SpatialPoint}
	 * @return 聚合结果列表
	 * @throws IllegalArgumentException 当坐标集合为空时抛出
	 * @throws NullPointerException     centroidMapper 为 null 时抛出
	 * @since 2.1.0
	 */
	public static <T extends SpatialPoint> List<ClusterResult<T>> clusterByGrid(final Collection<T> spatialPoints,
																				final Function<Coordinate, T> centroidMapper) {
		return clusterByGrid(spatialPoints, DEFAULT_GRID_SIZE, centroidMapper);
	}

	/**
	 * 基于网格的坐标聚合（自定义网格大小，Coordinate快捷版本）
	 * <p>
	 * 将经纬度按指定网格大小向下取整划分网格，同网格内的多个点归并为一个代表点（质心）。
	 * 集合中的 null 坐标会被自动过滤。
	 * </p>
	 *
	 * @param coordinates 待聚合的坐标集合
	 * @param gridSize    网格大小（单位：度）
	 * @return 聚合结果列表
	 * @throws IllegalArgumentException 当坐标集合为空或 gridSize 不大于 0 时抛出
	 * @since 2.1.0
	 */
	public static List<ClusterResult<Coordinate>> clusterByGrid(final Collection<Coordinate> coordinates, final double gridSize) {
		return clusterByGrid(coordinates, gridSize, coordinate -> coordinate);
	}

	/**
	 * 基于网格的坐标聚合（使用自定义网格大小，泛型主版本）
	 * <p>
	 * 将经纬度按指定网格大小向下取整划分网格，同网格内的多个点归并为一个代表点（质心）。
	 * 集合中的 null 元素会被自动过滤。
	 * </p>
	 *
	 * @param spatialPoints  待聚合的点集合，元素需要实现 {@link SpatialPoint}
	 * @param gridSize       网格大小（单位：度）
	 * @param centroidMapper 映射函数：将计算出的质心 {@link Coordinate} 转换为目标类型T
	 * @param <T>            点位类型，继承 {@link SpatialPoint}
	 * @return 聚合结果列表
	 * @throws IllegalArgumentException 当坐标集合为空或 gridSize 不大于 0 时抛出
	 * @throws NullPointerException     centroidMapper 为 null 时抛出
	 * @since 2.1.0
	 */
	public static <T extends SpatialPoint> List<ClusterResult<T>> clusterByGrid(final Collection<T> spatialPoints,
																				final double gridSize,
																				final Function<Coordinate, T> centroidMapper) {
		Validate.notEmpty(spatialPoints, "spatialPoints 不可为空");
		Validate.isTrue(gridSize > 0, "gridSize 必须大于0");
		Validate.notNull(centroidMapper, "centroidMapper 不可为 null");

		Map<Long, List<T>> grouped = new LinkedHashMap<>();
		for (T p : spatialPoints) {
			if (p == null) {
				continue;
			}

			long gridX = (long) Math.floor(p.getLongitude().doubleValue() / gridSize);
			long gridY = (long) Math.floor(p.getLatitude().doubleValue() / gridSize);

			long gridKey = gridX * 4294967296L + (gridY & 0xFFFFFFFFL);
			grouped.computeIfAbsent(gridKey, k -> new ArrayList<>()).add(p);
		}

		List<ClusterResult<T>> results = new ArrayList<>(grouped.size());
		for (List<T> members : grouped.values()) {
			results.add(new ClusterResult<T>(centroid(members, centroidMapper),
				Collections.unmodifiableList(members)));
		}
		return results;
	}

	/**
	 * 基于距离半径的坐标聚合（Coordinate快捷版本）
	 * <p>
	 * 使用 JTS {@link STRtree} 空间索引加速近邻查询。
	 * 以未访问点为种子，将半径范围内的点归为一簇并标记为已访问。
	 * 距离计算采用大圆距离公式 {@link #calculateGreatCircleDistance(double, double, double, double)}。
	 * </p>
	 * <h3>注意</h3>
	 * <p>
	 * 该算法仅做种子邻域匹配，<strong>不具备链式传递连通聚类能力</strong>。
	 * 集合中的 null 坐标会被自动过滤。
	 * </p>
	 *
	 * @param coordinates   待聚合的坐标集合
	 * @param radiusInMeter 聚合半径（单位：米）
	 * @return 聚合结果列表
	 * @throws IllegalArgumentException 当坐标集合为空或 radiusInMeter 不大于 0 时抛出
	 * @since 2.1.0
	 */
	public static List<ClusterResult<Coordinate>> clusterByRadius(final Collection<Coordinate> coordinates,
																  final double radiusInMeter) {
		return clusterByRadius(coordinates, radiusInMeter, coordinate -> coordinate);
	}

	/**
	 * 基于距离半径的坐标聚合（泛型主版本）
	 * <p>
	 * 使用 JTS {@link STRtree} 空间索引加速近邻查询。
	 * 以未访问点为种子，把半径内的点归为一簇并标记为已访问。
	 * 距离计算采用大圆距离公式 {@link #calculateGreatCircleDistance(double, double, double, double)}。
	 * </p>
	 * <h3>注意</h3>
	 * <p>
	 * 该算法仅从种子向外做一层范围匹配，<strong>不具备链式传递连通聚类能力</strong>。
	 * 集合中的 null 元素会被自动过滤。
	 * </p>
	 *
	 * @param spatialPoints   待聚合的点集合，元素需要实现 {@link SpatialPoint}
	 * @param radiusInMeter   聚合半径（单位：米）
	 * @param centroidMapper  映射函数：将计算出的质心 {@link Coordinate} 转换为目标类型T
	 * @param <T>             点位类型，继承 {@link SpatialPoint}
	 * @return 聚合结果列表
	 * @throws IllegalArgumentException 当坐标集合为空或 radiusInMeter 不大于 0 时抛出
	 * @throws NullPointerException     centroidMapper 为 null 时抛出
	 * @since 2.1.0
	 */
	public static <T extends SpatialPoint> List<ClusterResult<T>> clusterByRadius(final Collection<T> spatialPoints,
																				  final double radiusInMeter,
																				  final Function<Coordinate, T> centroidMapper) {
		Validate.notEmpty(spatialPoints, "spatialPoints 不可为空");
		Validate.isTrue(radiusInMeter > 0, "radiusInMeter 必须大于0");
		Validate.notNull(centroidMapper, "centroidMapper 不可为 null");

		STRtree index = new STRtree();
		for (T p : spatialPoints) {
			double lon = p.getLongitude().doubleValue();
			double lat = p.getLatitude().doubleValue();
			index.insert(new Envelope(lon, lon, lat, lat), p);
		}
		index.build();

		List<ClusterResult<T>> clusters = new ArrayList<>();
		Set<T> visited = new HashSet<>();

		for (T seed : spatialPoints) {
			if (visited.contains(seed)) {
				continue;
			}

			List<T> currentCluster = new ArrayList<>();
			currentCluster.add(seed);
			visited.add(seed);

			double seedLon = seed.getLongitude().doubleValue();
			double seedLat = seed.getLatitude().doubleValue();

			double deltaLat = radiusInMeter / GeoConstants.METER_PER_DEGREE_LAT;
			double cosLat = Math.max(Math.cos(Math.toRadians(seedLat)), MIN_COS_LATITUDE);
			double deltaLon = radiusInMeter / (GeoConstants.METER_PER_DEGREE_LAT * cosLat);

			Envelope searchEnv = new Envelope(
				seedLon - deltaLon, seedLon + deltaLon,
				seedLat - deltaLat, seedLat + deltaLat
			);

			@SuppressWarnings("unchecked")
			List<T> candidates = index.query(searchEnv);

			for (T candidate : candidates) {
				if (!visited.contains(candidate)) {
					double distInMeter = calculateGreatCircleDistance(
						seedLat, seedLon,
						candidate.getLatitude().doubleValue(), candidate.getLongitude().doubleValue()
					);

					if (distInMeter <= radiusInMeter) {
						currentCluster.add(candidate);
						visited.add(candidate);
					}
				}
			}
			clusters.add(new ClusterResult<>(centroid(currentCluster, centroidMapper),
				Collections.unmodifiableList(currentCluster)));
		}

		return clusters;
	}

	/**
	 * 计算簇内所有点的质心（经纬度算术平均）
	 * <p>
	 * 多点簇对经度、纬度分别求和再除以点数。
	 * <b>注意：算术均值，不是球面质心；跨±180°经线场景结果会异常。</b>
	 * <p>
	 * 质心的 {@link CoordinateType} 继承簇内第一个点的 {@link SpatialPoint#getType()}；
	 * 若同一个簇混入多种坐标类型，结果存在歧义，调用方应保证同簇坐标系一致。
	 * </p>
	 *
	 * @param members         簇内点位列表
	 * @param centroidMapper  映射函数：把质心 {@link Coordinate} 转为目标T
	 * @param <T>             点位类型，继承 {@link SpatialPoint}
	 * @return 聚合代表点；单点簇直接返回原点位
	 * @throws NullPointerException     centroidMapper 为 null 时抛出
	 * @since 2.1.0
	 */
	private static <T extends SpatialPoint> T centroid(final List<T> members, final Function<Coordinate, T> centroidMapper) {
		if (members.size() == 1) {
			return members.get(0);
		}

		BigDecimal lonSum = BigDecimal.ZERO;
		BigDecimal latSum = BigDecimal.ZERO;
		for (SpatialPoint member : members) {
			lonSum = lonSum.add(member.getLongitude());
			latSum = latSum.add(member.getLatitude());
		}

		BigDecimal count = BigDecimal.valueOf(members.size());
		BigDecimal centerLon = lonSum.divide(count, CENTROID_SCALE, RoundingMode.HALF_UP);
		BigDecimal centerLat = latSum.divide(count, CENTROID_SCALE, RoundingMode.HALF_UP);

		return centroidMapper.apply(new Coordinate(centerLon, centerLat, members.get(0).getType()));
	}

	/**
	 * 将坐标集合转换为闭合的 WGS84 坐标列表
	 * <p>
	 * 过滤空坐标，转换为 WGS84 坐标系，如果首尾坐标不相等则自动闭合。
	 * </p>
	 *
	 * @param coordinates    原始坐标集合
	 * @param minSizeMessage 最小数量错误消息前缀
	 * @return 闭合的 WGS84 坐标列表
	 * @throws IllegalArgumentException 当有效坐标少于 3 个时抛出
	 * @since 2.1.0
	 */
	private static List<Coordinate> toClosedWgs84Vertices(final Collection<Coordinate> coordinates, final String minSizeMessage) {
		List<Coordinate> wgs84Coordinates = coordinates.stream()
			.filter(Objects::nonNull)
			.map(Coordinate::toWGS84)
			.collect(Collectors.toCollection(ArrayList::new));

		if (wgs84Coordinates.size() < 3) {
			throw new IllegalArgumentException(minSizeMessage + wgs84Coordinates.size() + "个");
		}

		Coordinate first = wgs84Coordinates.get(0);
		Coordinate last = wgs84Coordinates.get(wgs84Coordinates.size() - 1);
		if (!isSpatiallyEqual(first, last)) {
			wgs84Coordinates.add(first);
		}
		return wgs84Coordinates;
	}

	/**
	 * 构建多边形
	 * <p>
	 * 使用 JTS {@link IsValidOp} 验证几何体拓扑有效性，
	 * 如果无效则使用 {@link GeometryFixer#fix(Geometry)} 自动修复。
	 * </p>
	 *
	 * @param positions 多边形顶点坐标数组
	 * @return 多边形（有效时返回原多边形，无效时返回修复后的多边形）
	 * @since 2.1.0
	 */
	private static Polygon buildFixedPolygon(final org.locationtech.jts.geom.Coordinate[] positions) {
		LinearRing linearRing = GeoConstants.getGeometryFactory().createLinearRing(positions);
		Polygon geometry = GeoConstants.getGeometryFactory().createPolygon(linearRing, null);

		IsValidOp validOp = new IsValidOp(geometry);
		if (validOp.getValidationError() != null) {
			return (Polygon) GeometryFixer.fix(geometry);
		}
		return geometry;
	}

	/**
	 * 计算两点间的大圆球面距离
	 * <p>
	 * 使用基于 atan2 的大圆距离公式计算两点间的大圆距离（米）。
	 * 在极近距离和极远距离下数值稳定性优于 Haversine 半正矢公式。
	 * 仅用于聚合过滤，正式距离计算请使用 {@link #calculateDistance(Coordinate, Coordinate)}（椭球大地线）。
	 * </p>
	 *
	 * <h3>计算公式</h3>
	 * <pre>
	 * radLat = lat * π / 180
	 * radLon = lon * π / 180
	 * dLat = radLat2 - radLat1
	 * dLon = radLon2 - radLon1
	 *
	 * y = sqrt( (cosφ2 * sinΔλ)² + (cosφ1 * sinφ2 - sinφ1 * cosφ2 * cosΔλ)² )
	 * x = sinφ1 * sinφ2 + cosφ1 * cosφ2 * cosΔλ
	 * distance = R * atan2(y, x)
	 * </pre>
	 *
	 * @param lat1 点1纬度（度）
	 * @param lon1 点1经度（度）
	 * @param lat2 点2纬度（度）
	 * @param lon2 点2经度（度）
	 * @return 两点间的大圆球面距离（米）
	 * @since 2.1.0
	 */
	private static double calculateGreatCircleDistance(double lat1, double lon1, double lat2, double lon2) {
		double radLat1 = Math.toRadians(lat1);
		double radLon1 = Math.toRadians(lon1);
		double radLat2 = Math.toRadians(lat2);
		double radLon2 = Math.toRadians(lon2);

		double dLon = radLon2 - radLon1;

		double sinLat1 = Math.sin(radLat1);
		double cosLat1 = Math.cos(radLat1);
		double sinLat2 = Math.sin(radLat2);
		double cosLat2 = Math.cos(radLat2);
		double sinDLon = Math.sin(dLon);
		double cosDLon = Math.cos(dLon);

		double term1 = cosLat2 * sinDLon;
		double term2 = cosLat1 * sinLat2 - sinLat1 * cosLat2 * cosDLon;

		double y = Math.sqrt(term1 * term1 + term2 * term2);
		double x = sinLat1 * sinLat2 + cosLat1 * cosLat2 * cosDLon;

		double centralAngle = Math.atan2(y, x);

		return GeoConstants.EARTH_RADIUS_METER * centralAngle;
	}
}
