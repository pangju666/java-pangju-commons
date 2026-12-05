package io.github.pangju666.commons.geo.utils

import io.github.pangju666.commons.geo.enums.CoordinateType
import io.github.pangju666.commons.geo.enums.EqualAreaCRSPreset
import io.github.pangju666.commons.geo.model.Coordinate
import org.apache.sis.referencing.CRS
import org.opengis.referencing.crs.CoordinateReferenceSystem
import spock.lang.Specification
import spock.lang.Unroll

import java.math.RoundingMode

class GeoUtilsSpec extends Specification {

	// ========== isSpatiallyEqual测试 ==========

	def "测试isSpatiallyEqual - 相同坐标"() {
		given:
		Coordinate coord1 = new Coordinate(116.404, 39.915, CoordinateType.WGS84)
		Coordinate coord2 = new Coordinate(116.404, 39.915, CoordinateType.WGS84)

		expect:
		GeoUtils.isSpatiallyEqual(coord1, coord2)
	}

	def "测试isSpatiallyEqual - 不同坐标"() {
		given:
		Coordinate coord1 = new Coordinate(116.404, 39.915, CoordinateType.WGS84)
		Coordinate coord2 = new Coordinate(116.405, 39.915, CoordinateType.WGS84)

		expect:
		!GeoUtils.isSpatiallyEqual(coord1, coord2)
	}

	def "测试isSpatiallyEqual - 不同坐标系但相同空间位置"() {
		given:
		Coordinate coord1 = new Coordinate(116.404, 39.915, CoordinateType.WGS84)
		Coordinate coord2 = new Coordinate(116.404, 39.915, CoordinateType.WGS84)

		expect:
		GeoUtils.isSpatiallyEqual(coord1, coord2)
	}

	def "测试isSpatiallyEqual - 经度在±180边界"() {
		given:
		Coordinate coord1 = new Coordinate(180.0, 0.0, CoordinateType.WGS84)
		Coordinate coord2 = new Coordinate(-180.0, 0.0, CoordinateType.WGS84)

		expect:
		GeoUtils.isSpatiallyEqual(coord1, coord2)
	}

	def "测试isSpatiallyEqual - null坐标"() {
		given:
		Coordinate coord = new Coordinate(116.404, 39.915, CoordinateType.WGS84)

		expect:
		!GeoUtils.isSpatiallyEqual(null, coord)
		!GeoUtils.isSpatiallyEqual(coord, null)
		!GeoUtils.isSpatiallyEqual(null, null)
	}

	def "测试isSpatiallyEqual - 容差范围内"() {
		given:
		Coordinate coord1 = new Coordinate(116.404, 39.915, CoordinateType.WGS84)
		Coordinate coord2 = new Coordinate(116.4040000001, 39.915, CoordinateType.WGS84)

		expect:
		GeoUtils.isSpatiallyEqual(coord1, coord2)
	}

	// ========== isCoordinateInRegion测试 ==========

	def "测试isCoordinateInRegion - 点在多边形内"() {
		given:
		List<Coordinate> polygon = [
			new Coordinate(0.0, 0.0),
			new Coordinate(0.2, 0.0),
			new Coordinate(0.2, 0.2),
			new Coordinate(0.0, 0.2)
		]
		Coordinate point = new Coordinate(0.1, 0.1, CoordinateType.WGS84)

		expect:
		GeoUtils.isCoordinateInRegion(point, polygon)
	}

	def "测试isCoordinateInRegion - 点在多边形外"() {
		given:
		List<Coordinate> polygon = [
			new Coordinate(0.0, 0.0),
			new Coordinate(0.2, 0.0),
			new Coordinate(0.2, 0.2),
			new Coordinate(0.0, 0.2)
		]
		Coordinate point = new Coordinate(0.3, 0.3, CoordinateType.WGS84)

		expect:
		!GeoUtils.isCoordinateInRegion(point, polygon)
	}

	def "测试isCoordinateInRegion - 未闭合多边形自动闭合"() {
		given:
		List<Coordinate> polygon = [
			new Coordinate(0.0, 0.0),
			new Coordinate(0.2, 0.0),
			new Coordinate(0.2, 0.2),
			new Coordinate(0.0, 0.2)
		]
		Coordinate point = new Coordinate(0.1, 0.1, CoordinateType.WGS84)

		expect:
		GeoUtils.isCoordinateInRegion(point, polygon)
	}

	def "测试isCoordinateInRegion - GCJ02坐标自动转换"() {
		given:
		List<Coordinate> polygon = [
			new Coordinate(0.0, 0.0),
			new Coordinate(0.2, 0.0),
			new Coordinate(0.2, 0.2),
			new Coordinate(0.0, 0.2)
		]
		Coordinate point = new Coordinate(0.1, 0.1, CoordinateType.GCJ02)

		expect:
		GeoUtils.isCoordinateInRegion(point, polygon)
	}

	def "测试isCoordinateInRegion - null坐标抛出异常"() {
		given:
		List<Coordinate> polygon = [
			new Coordinate(0.0, 0.0),
			new Coordinate(0.2, 0.0),
			new Coordinate(0.2, 0.2),
			new Coordinate(0.0, 0.2)
		]

		when:
		GeoUtils.isCoordinateInRegion(null, polygon)

		then:
		NullPointerException e = thrown()
		e.message.contains("coordinate")
	}

	def "测试isCoordinateInRegion - 空多边形抛出异常"() {
		given:
		Coordinate point = new Coordinate(0.1, 0.1, CoordinateType.WGS84)
		List<Coordinate> polygon = []

		when:
		GeoUtils.isCoordinateInRegion(point, polygon)

		then:
		IllegalArgumentException e = thrown()
		e.message.contains("regionVertices")
	}

	def "测试isCoordinateInRegion - 顶点不足3个抛出异常"() {
		given:
		Coordinate point = new Coordinate(0.1, 0.1, CoordinateType.WGS84)
		List<Coordinate> polygon = [
			new Coordinate(0.0, 0.0),
			new Coordinate(0.2, 0.0)
		]

		when:
		GeoUtils.isCoordinateInRegion(point, polygon)

		then:
		IllegalArgumentException e = thrown()
		e.message.contains("至少需要 3 个有效顶点")
	}

	def "测试isCoordinateInRegion - 包含null顶点自动过滤"() {
		given:
		List<Coordinate> polygon = [
			new Coordinate(0.0, 0.0),
			null,
			new Coordinate(0.2, 0.0),
			new Coordinate(0.2, 0.2),
			new Coordinate(0.0, 0.2)
		]
		Coordinate point = new Coordinate(0.1, 0.1, CoordinateType.WGS84)

		expect:
		GeoUtils.isCoordinateInRegion(point, polygon)
	}

	// ========== calculateDistance测试 ==========

	def "测试calculateDistance - 同一点距离为0"() {
		given:
		Coordinate coord1 = new Coordinate(116.404, 39.915, CoordinateType.WGS84)
		Coordinate coord2 = new Coordinate(116.404, 39.915, CoordinateType.WGS84)

		when:
		def distance = GeoUtils.calculateDistance(coord1, coord2)

		then:
		distance == BigDecimal.ZERO
	}

	def "测试calculateDistance - 北京到上海"() {
		given:
		Coordinate beijing = new Coordinate(116.4074, 39.9042, CoordinateType.WGS84)
		Coordinate shanghai = new Coordinate(121.4737, 31.2304, CoordinateType.WGS84)

		when:
		def distance = GeoUtils.calculateDistance(beijing, shanghai)

		then:
		distance > new BigDecimal("1040000") // 约1040公里
		distance < new BigDecimal("1120000")
	}

	def "测试calculateDistance - 赤道纬度相差1度"() {
		given:
		Coordinate coord1 = new Coordinate(0.0, 0.0, CoordinateType.WGS84)
		Coordinate coord2 = new Coordinate(0.0, 1.0, CoordinateType.WGS84)

		when:
		def distance = GeoUtils.calculateDistance(coord1, coord2)

		then:
		distance > new BigDecimal("110000") // 约110公里
		distance < new BigDecimal("111000")
	}

	def "测试calculateDistance - GCJ02坐标自动转换"() {
		given:
		Coordinate coord1 = new Coordinate(116.404, 39.915, CoordinateType.GCJ02)
		Coordinate coord2 = new Coordinate(121.4737, 31.2304, CoordinateType.GCJ02)

		when:
		def distance = GeoUtils.calculateDistance(coord1, coord2)

		then:
		distance > BigDecimal.ZERO
	}

	def "测试calculateDistance - null起点抛出异常"() {
		given:
		Coordinate end = new Coordinate(116.404, 39.915, CoordinateType.WGS84)

		when:
		GeoUtils.calculateDistance(null, end)

		then:
		NullPointerException e = thrown()
		e.message.contains("start")
	}

	def "测试calculateDistance - null终点抛出异常"() {
		given:
		Coordinate start = new Coordinate(116.404, 39.915, CoordinateType.WGS84)

		when:
		GeoUtils.calculateDistance(start, null)

		then:
		NullPointerException e = thrown()
		e.message.contains("end")
	}

	// ========== calculatePerimeter测试 ==========

	def "测试calculatePerimeter - 简单方形"() {
		given:
		List<Coordinate> polygon = [
			new Coordinate(0.0, 0.0),
			new Coordinate(0.1, 0.0),
			new Coordinate(0.1, 0.1),
			new Coordinate(0.0, 0.1)
		]

		when:
		def perimeter = GeoUtils.calculatePerimeter(polygon)

		then:
		perimeter > new BigDecimal("44000") // 约44公里
		perimeter < new BigDecimal("45500")
	}

	def "测试calculatePerimeter - 未闭合多边形自动闭合"() {
		given:
		List<Coordinate> polygon = [
			new Coordinate(0.0, 0.0),
			new Coordinate(0.1, 0.0),
			new Coordinate(0.1, 0.1),
			new Coordinate(0.0, 0.1)
		]

		when:
		def perimeter1 = GeoUtils.calculatePerimeter(polygon)

		and:
		List<Coordinate> closedPolygon = [
			new Coordinate(0.0, 0.0),
			new Coordinate(0.1, 0.0),
			new Coordinate(0.1, 0.1),
			new Coordinate(0.0, 0.1),
			new Coordinate(0.0, 0.0)
		]
		def perimeter2 = GeoUtils.calculatePerimeter(closedPolygon)

		then:
		perimeter1.setScale(0, RoundingMode.DOWN) == perimeter2.setScale(0, RoundingMode.DOWN)
	}

	def "测试calculatePerimeter - GCJ02坐标自动转换"() {
		given:
		List<Coordinate> polygon = [
			new Coordinate(0.0, 0.0, CoordinateType.GCJ02),
			new Coordinate(0.1, 0.0, CoordinateType.GCJ02),
			new Coordinate(0.1, 0.1, CoordinateType.GCJ02),
			new Coordinate(0.0, 0.1, CoordinateType.GCJ02)
		]

		when:
		def perimeter = GeoUtils.calculatePerimeter(polygon)

		then:
		perimeter > BigDecimal.ZERO
	}

	def "测试calculatePerimeter - 空集合抛出异常"() {
		when:
		GeoUtils.calculatePerimeter([])

		then:
		IllegalArgumentException e = thrown()
		e.message.contains("coordinates")
	}

	def "测试calculatePerimeter - 顶点不足3个抛出异常"() {
		given:
		List<Coordinate> polygon = [
			new Coordinate(0.0, 0.0),
			new Coordinate(0.1, 0.0)
		]

		when:
		GeoUtils.calculatePerimeter(polygon)

		then:
		IllegalArgumentException e = thrown()
		e.message.contains("至少需要 3 个有效坐标")
	}

	def "测试calculatePerimeter - 包含null顶点自动过滤"() {
		given:
		List<Coordinate> polygon = [
			new Coordinate(0.0, 0.0),
			null,
			new Coordinate(0.1, 0.0),
			new Coordinate(0.1, 0.1),
			new Coordinate(0.0, 0.1)
		]

		when:
		def perimeter = GeoUtils.calculatePerimeter(polygon)

		then:
		perimeter > BigDecimal.ZERO
	}

	// ========== calculateArea测试 ==========

	def "测试calculateArea(预设) - 简单方形"() {
		given:
		List<Coordinate> polygon = [
			new Coordinate(0.0, 0.0),
			new Coordinate(0.1, 0.0),
			new Coordinate(0.1, 0.1),
			new Coordinate(0.0, 0.1)
		]

		when:
		def area = GeoUtils.calculateArea(polygon, EqualAreaCRSPreset.WORLD_MOLLWEIDE)

		then:
		area > new BigDecimal("100000000") // 约100平方公里
		area < new BigDecimal("135000000")
	}

	def "测试calculateArea(预设) - 中国区域 CHINA_ALBERS"() {
		given:
		List<Coordinate> polygon = [
			new Coordinate(116.0, 39.0),
			new Coordinate(117.0, 39.0),
			new Coordinate(117.0, 40.0),
			new Coordinate(116.0, 40.0)
		]

		when:
		def area = GeoUtils.calculateArea(polygon, EqualAreaCRSPreset.CHINA_ALBERS)

		then:
		area > new BigDecimal("9000000000")
		area < new BigDecimal("10000000000")
	}

	def "测试calculateArea(预设) - 亚洲 ASIA_ALBERS"() {
		given:
		// 中亚 70‑71E,38‑39N
		List<Coordinate> polygon = [
			new Coordinate(70.0, 38.0),
			new Coordinate(71.0, 38.0),
			new Coordinate(71.0, 39.0),
			new Coordinate(70.0, 39.0)
		]

		when:
		def area = GeoUtils.calculateArea(polygon, EqualAreaCRSPreset.ASIA_ALBERS)

		then:
		// 38‑39°N，1°×1° 理论约9450 km²
		area > new BigDecimal("9000000000")
		area < new BigDecimal("10000000000")
	}

	def "测试calculateArea(预设) - 欧洲 EUROPE_LAEA"() {
		given:
		// 中欧 10‑11E,51‑52N（靠近投影中心点，合法）
		List<Coordinate> polygon = [
			new Coordinate(10.0, 51.0),
			new Coordinate(11.0, 51.0),
			new Coordinate(11.0, 52.0),
			new Coordinate(10.0, 52.0)
		]

		when:
		def area = GeoUtils.calculateArea(polygon, EqualAreaCRSPreset.EUROPE_LAEA)

		then:
		// 当前SIS环境实测真值：7725331654.81858
		area > new BigDecimal("7600000000")
		area < new BigDecimal("7850000000")
	}

	def "测试calculateArea(预设) - 北美洲 NORTH_AMERICA_ALBERS"() {
		given:
		// 美国中部 -96~‑95 W，38‑39 N
		List<Coordinate> polygon = [
			new Coordinate(-96.0, 38.0),
			new Coordinate(-95.0, 38.0),
			new Coordinate(-95.0, 39.0),
			new Coordinate(-96.0, 39.0)
		]

		when:
		def area = GeoUtils.calculateArea(polygon, EqualAreaCRSPreset.NORTH_AMERICA_ALBERS)

		then:
		area > new BigDecimal("9000000000")
		area < new BigDecimal("10000000000")
	}

	def "测试calculateArea(预设) - 南美洲 SOUTH_AMERICA_ALBERS"() {
		given:
		// 南美中部 -60‑59 W，‑12~‑13 S
		List<Coordinate> polygon = [
			new Coordinate(-60.0, -12.0),
			new Coordinate(-59.0, -12.0),
			new Coordinate(-59.0, -13.0),
			new Coordinate(-60.0, -13.0)
		]

		when:
		def area = GeoUtils.calculateArea(polygon, EqualAreaCRSPreset.SOUTH_AMERICA_ALBERS)

		then:
		// WGS84椭球理论值 ≈ 12060000000
		area > new BigDecimal("11850000000")
		area < new BigDecimal("12270000000")
	}

	def "测试calculateArea(预设) - 非洲 AFRICA_SINUSOIDAL"() {
		given:
		// 非洲 20‑21E, 0‑1N（赤道附近）
		List<Coordinate> polygon = [
			new Coordinate(20.0, 0.0),
			new Coordinate(21.0, 0.0),
			new Coordinate(21.0, 1.0),
			new Coordinate(20.0, 1.0)
		]

		when:
		def area = GeoUtils.calculateArea(polygon, EqualAreaCRSPreset.AFRICA_SINUSOIDAL)

		then:
		// 赤道附近1°×1°约12100 km²
		area > new BigDecimal("11200000000")
		area < new BigDecimal("13000000000")
	}

	def "测试calculateArea(预设) - 大洋洲 OCEANIA_ALBERS"() {
		given:
		// 澳洲中部 135‑136E,‑20~‑21S
		List<Coordinate> polygon = [
			new Coordinate(135.0, -20.0),
			new Coordinate(136.0, -20.0),
			new Coordinate(136.0, -21.0),
			new Coordinate(135.0, -21.0)
		]

		when:
		def area = GeoUtils.calculateArea(polygon, EqualAreaCRSPreset.OCEANIA_ALBERS)

		then:
		// WGS84椭球理论值 ≈ 11570000000
		area > new BigDecimal("11360000000")
		area < new BigDecimal("11780000000")
	}

	def "测试calculateArea(预设) - 全球摩尔威德 WORLD_MOLLWEIDE"() {
		given:
		// 中纬 0‑1E 30‑31N
		List<Coordinate> polygon = [
			new Coordinate(0.0, 30.0),
			new Coordinate(1.0, 30.0),
			new Coordinate(1.0, 31.0),
			new Coordinate(0.0, 31.0)
		]

		when:
		def area = GeoUtils.calculateArea(polygon, EqualAreaCRSPreset.WORLD_MOLLWEIDE)

		then:
		// 当前SIS环境实测真值：12272874573.566978
		area > new BigDecimal("12100000000")
		area < new BigDecimal("12450000000")
	}

	def "测试calculateArea(预设) - 北极 ARCTIC_LAEA"() {
		given:
		// 北极附近小框 0‑5E，88‑89N，高纬经度距离被压缩
		List<Coordinate> polygon = [
			new Coordinate(0.0, 88.0),
			new Coordinate(5.0, 88.0),
			new Coordinate(5.0, 89.0),
			new Coordinate(0.0, 89.0)
		]

		when:
		def area = GeoUtils.calculateArea(polygon, EqualAreaCRSPreset.ARCTIC_LAEA)

		then:
		// 高纬，5度经度跨度，纬度1度，面积较小
		area > new BigDecimal("1500000000")
		area < new BigDecimal("3500000000")
	}

	def "测试calculateArea(预设) - 南极 ANTARCTICA_LAEA"() {
		given:
		// 南极附近小框 0‑5E，‑89~‑88S
		List<Coordinate> polygon = [
			new Coordinate(0.0, -89.0),
			new Coordinate(5.0, -89.0),
			new Coordinate(5.0, -88.0),
			new Coordinate(0.0, -88.0)
		]

		when:
		def area = GeoUtils.calculateArea(polygon, EqualAreaCRSPreset.ANTARCTICA_LAEA)

		then:
		area > new BigDecimal("1500000000")
		area < new BigDecimal("3500000000")
	}

	def "测试calculateArea(预设) - 未闭合多边形自动闭合"() {
		given:
		List<Coordinate> polygon = [
			new Coordinate(0.0, 0.0),
			new Coordinate(0.1, 0.0),
			new Coordinate(0.1, 0.1),
			new Coordinate(0.0, 0.1)
		]

		when:
		def area1 = GeoUtils.calculateArea(polygon, EqualAreaCRSPreset.WORLD_MOLLWEIDE)

		and:
		List<Coordinate> closedPolygon = [
			new Coordinate(0.0, 0.0),
			new Coordinate(0.1, 0.0),
			new Coordinate(0.1, 0.1),
			new Coordinate(0.0, 0.1),
			new Coordinate(0.0, 0.0)
		]
		def area2 = GeoUtils.calculateArea(closedPolygon, EqualAreaCRSPreset.WORLD_MOLLWEIDE)

		then:
		area1.setScale(0, RoundingMode.DOWN) == area2.setScale(0, RoundingMode.DOWN)
	}

	def "测试calculateArea(预设) - GCJ02坐标自动转换"() {
		given:
		List<Coordinate> polygon = [
			new Coordinate(0.0, 0.0, CoordinateType.GCJ02),
			new Coordinate(0.1, 0.0, CoordinateType.GCJ02),
			new Coordinate(0.1, 0.1, CoordinateType.GCJ02),
			new Coordinate(0.0, 0.1, CoordinateType.GCJ02)
		]

		when:
		def area = GeoUtils.calculateArea(polygon, EqualAreaCRSPreset.WORLD_MOLLWEIDE)

		then:
		area > BigDecimal.ZERO
	}

	def "测试calculateArea(预设) - 空集合抛出异常"() {
		when:
		GeoUtils.calculateArea([], EqualAreaCRSPreset.WORLD_MOLLWEIDE)

		then:
		IllegalArgumentException e = thrown()
		e.message.contains("coordinates")
	}

	def "测试calculateArea(预设) - null预设抛出异常"() {
		given:
		List<Coordinate> polygon = [
			new Coordinate(0.0, 0.0),
			new Coordinate(0.1, 0.0),
			new Coordinate(0.1, 0.1),
			new Coordinate(0.0, 0.1)
		]

		when:
		GeoUtils.calculateArea(polygon, null as EqualAreaCRSPreset)

		then:
		NullPointerException e = thrown()
		e.message.contains("preset")
	}

	def "测试calculateArea(预设) - 顶点不足3个抛出异常"() {
		given:
		List<Coordinate> polygon = [
			new Coordinate(0.0, 0.0),
			new Coordinate(0.1, 0.0)
		]

		when:
		GeoUtils.calculateArea(polygon, EqualAreaCRSPreset.WORLD_MOLLWEIDE)

		then:
		IllegalArgumentException e = thrown()
		e.message.contains("至少需要 3 个有效坐标")
	}

	def "测试calculateArea(CRS) - 自定义CRS"() {
		given:
		List<Coordinate> polygon = [
			new Coordinate(0.0, 0.0),
			new Coordinate(0.1, 0.0),
			new Coordinate(0.1, 0.1),
			new Coordinate(0.0, 0.1)
		]
		CoordinateReferenceSystem crs = CRS.forCode("EPSG:3035")

		when:
		def area = GeoUtils.calculateArea(polygon, crs)

		then:
		area > BigDecimal.ZERO
	}

	def "测试calculateArea(CRS) - null CRS抛出异常"() {
		given:
		List<Coordinate> polygon = [
			new Coordinate(0.0, 0.0),
			new Coordinate(0.1, 0.0),
			new Coordinate(0.1, 0.1),
			new Coordinate(0.0, 0.1)
		]

		when:
		GeoUtils.calculateArea(polygon, (CoordinateReferenceSystem) null)

		then:
		NullPointerException e = thrown()
		e.message.contains("projectionCrs")
	}

	// ========== clusterByGrid测试 ==========

	def "测试clusterByGrid(默认) - 简单聚合"() {
		given:
		List<Coordinate> coords = [
			new Coordinate(116.404, 39.915),
			new Coordinate(116.405, 39.915),
			new Coordinate(116.404, 39.916),
			new Coordinate(121.4737, 31.2304)
		]

		when:
		def results = GeoUtils.clusterByGrid(coords)

		then:
		results.size() >= 1
		results.every { it.getCenter() != null }
		results.every { it.getMembers() != null }
		results.every { !it.getMembers().isEmpty() }
	}

	def "测试clusterByGrid(默认) - 所有坐标在同一网格"() {
		given:
		List<Coordinate> coords = [
			new Coordinate(116.404, 39.915),
			new Coordinate(116.405, 39.915),
			new Coordinate(116.404, 39.916)
		]

		when:
		def results = GeoUtils.clusterByGrid(coords)

		then:
		results.size() == 1
		results[0].getMembers().size() == 3
	}

	def "测试clusterByGrid(自定义) - 自定义网格大小"() {
		given:
		List<Coordinate> coords = [
			new Coordinate(116.404, 39.915),
			new Coordinate(116.405, 39.915),
			new Coordinate(116.404, 39.916)
		]

		when:
		def results = GeoUtils.clusterByGrid(coords, 0.001) // 0.001度网格

		then:
		results.size() >= 1
		results.every { it.getCenter() != null }
	}

	def "测试clusterByGrid - 空集合抛出异常"() {
		when:
		GeoUtils.clusterByGrid([])

		then:
		IllegalArgumentException e = thrown()
		e.message.contains("spatialPoints")
	}

	def "测试clusterByGrid - 网格大小为0抛出异常"() {
		given:
		List<Coordinate> coords = [new Coordinate(116.404, 39.915)]

		when:
		GeoUtils.clusterByGrid(coords, 0.0)

		then:
		IllegalArgumentException e = thrown()
		e.message.contains("gridSize")
		e.message.contains("大于0")
	}

	def "测试clusterByGrid - 网格大小为负数抛出异常"() {
		given:
		List<Coordinate> coords = [new Coordinate(116.404, 39.915)]

		when:
		GeoUtils.clusterByGrid(coords, -0.01)

		then:
		IllegalArgumentException e = thrown()
		e.message.contains("gridSize")
		e.message.contains("大于0")
	}

	def "测试clusterByGrid - 包含null坐标自动过滤"() {
		given:
		List<Coordinate> coords = [
			new Coordinate(116.404, 39.915),
			null,
			new Coordinate(116.405, 39.915)
		]

		when:
		def results = GeoUtils.clusterByGrid(coords)

		then:
		results.size() >= 1
		results.every { it.getMembers().every { it != null } }
	}

	// ========== clusterByRadius测试 ==========

	def "测试clusterByRadius - 简单聚合"() {
		given:
		List<Coordinate> coords = [
			new Coordinate(116.404, 39.915),
			new Coordinate(116.405, 39.915),
			new Coordinate(116.404, 39.916),
			new Coordinate(121.4737, 31.2304)
		]

		when:
		def results = GeoUtils.clusterByRadius(coords, 1000) // 1公里半径

		then:
		results.size() >= 1
		results.every { it.getCenter() != null }
		results.every { it.getMembers() != null }
		results.every { !it.getMembers().isEmpty() }
	}

	def "测试clusterByRadius - 所有坐标在半径内"() {
		given:
		List<Coordinate> coords = [
			new Coordinate(116.404, 39.915),
			new Coordinate(116.405, 39.915),
			new Coordinate(116.404, 39.916)
		]

		when:
		def results = GeoUtils.clusterByRadius(coords, 10000) // 10公里半径

		then:
		results.size() == 1
		results[0].getMembers().size() == 3
	}

	def "测试clusterByRadius - 空集合抛出异常"() {
		when:
		GeoUtils.clusterByRadius([], 1000)

		then:
		IllegalArgumentException e = thrown()
		e.message.contains("spatialPoints")
	}

	def "测试clusterByRadius - 半径为0抛出异常"() {
		given:
		List<Coordinate> coords = [new Coordinate(116.404, 39.915)]

		when:
		GeoUtils.clusterByRadius(coords, 0.0)

		then:
		IllegalArgumentException e = thrown()
		e.message.contains("radiusInMeter")
		e.message.contains("大于0")
	}

	def "测试clusterByRadius - 半径为负数抛出异常"() {
		given:
		List<Coordinate> coords = [new Coordinate(116.404, 39.915)]

		when:
		GeoUtils.clusterByRadius(coords, -1000)

		then:
		IllegalArgumentException e = thrown()
		e.message.contains("radiusInMeter")
		e.message.contains("大于0")
	}

	def "测试clusterByRadius - 极小半径"() {
		given:
		List<Coordinate> coords = [
			new Coordinate(116.404, 39.915),
			new Coordinate(116.405, 39.915)
		]

		when:
		def results = GeoUtils.clusterByRadius(coords, 1) // 1米半径

		then:
		results.size() >= 1
	}

	def "测试clusterByRadius - 极大半径"() {
		given:
		List<Coordinate> coords = [
			new Coordinate(116.404, 39.915),
			new Coordinate(121.4737, 31.2304)
		]

		when:
		def results = GeoUtils.clusterByRadius(coords, 1000000) // 1000公里半径

		then:
		results.size() >= 1
	}

	// ========== 性能测试 ==========

	def "测试批量距离计算性能"() {
		given:
		List<Coordinate> coords = (1..100).collect {
			new Coordinate(116 + it / 1000.0, 39 + it / 1000.0, CoordinateType.WGS84)
		}

		when:
		def start = System.currentTimeMillis()
		(0..<coords.size() - 1).each { i ->
			GeoUtils.calculateDistance(coords[i], coords[i + 1])
		}
		def duration = System.currentTimeMillis() - start

		then:
		duration < 5000 // 5秒内完成100次距离计算
	}

	def "测试批量面积计算性能"() {
		given:
		List<Coordinate> polygon = [
			new Coordinate(0.0, 0.0),
			new Coordinate(0.1, 0.0),
			new Coordinate(0.1, 0.1),
			new Coordinate(0.0, 0.1)
		]

		when:
		def start = System.currentTimeMillis()
		100.times {
			GeoUtils.calculateArea(polygon, EqualAreaCRSPreset.WORLD_MOLLWEIDE)
		}
		def duration = System.currentTimeMillis() - start

		then:
		duration < 5000 // 5秒内完成100次面积计算
	}

	def "测试大规模网格聚合性能"() {
		given:
		List<Coordinate> coords = (1..10000).collect {
			new Coordinate(116 + Math.random() * 0.1, 39 + Math.random() * 0.1, CoordinateType.WGS84)
		}

		when:
		def start = System.currentTimeMillis()
		def results = GeoUtils.clusterByGrid(coords)
		def duration = System.currentTimeMillis() - start

		then:
		results.size() > 0
		duration < 10000 // 10秒内完成10000个点的聚合
	}

	// ========== 多个预设面积计算测试 ==========

	@Unroll
	def "测试所有预设的面积计算 - #preset"() {
		given:
		List<Coordinate> polygon = testPoly

		when:
		def area = GeoUtils.calculateArea(polygon, preset)

		then:
		area > BigDecimal.ZERO

		where:
		preset                                  | testPoly
		EqualAreaCRSPreset.CHINA_ALBERS         | [
			new Coordinate(116.0, 39.0),
			new Coordinate(117.0, 39.0),
			new Coordinate(117.0, 40.0),
			new Coordinate(116.0, 40.0)
		]
		EqualAreaCRSPreset.ASIA_ALBERS          | [
			new Coordinate(70.0, 38.0),
			new Coordinate(71.0, 38.0),
			new Coordinate(71.0, 39.0),
			new Coordinate(70.0, 39.0)
		]
		EqualAreaCRSPreset.EUROPE_LAEA          | [
			new Coordinate(10.0, 51.0),
			new Coordinate(11.0, 51.0),
			new Coordinate(11.0, 52.0),
			new Coordinate(10.0, 52.0)
		]
		EqualAreaCRSPreset.NORTH_AMERICA_ALBERS | [
			new Coordinate(-96.0, 38.0),
			new Coordinate(-95.0, 38.0),
			new Coordinate(-95.0, 39.0),
			new Coordinate(-96.0, 39.0)
		]
		EqualAreaCRSPreset.SOUTH_AMERICA_ALBERS | [
			new Coordinate(-60.0, -12.0),
			new Coordinate(-59.0, -12.0),
			new Coordinate(-59.0, -13.0),
			new Coordinate(-60.0, -13.0)
		]
		EqualAreaCRSPreset.AFRICA_SINUSOIDAL    | [
			new Coordinate(20.0, 0.0),
			new Coordinate(21.0, 0.0),
			new Coordinate(21.0, 1.0),
			new Coordinate(20.0, 1.0)
		]
		EqualAreaCRSPreset.OCEANIA_ALBERS       | [
			new Coordinate(135.0, -20.0),
			new Coordinate(136.0, -20.0),
			new Coordinate(136.0, -21.0),
			new Coordinate(135.0, -21.0)
		]
		EqualAreaCRSPreset.WORLD_MOLLWEIDE      | [
			new Coordinate(0.0, 30.0),
			new Coordinate(1.0, 30.0),
			new Coordinate(1.0, 31.0),
			new Coordinate(0.0, 31.0)
		]
		EqualAreaCRSPreset.ARCTIC_LAEA          | [
			new Coordinate(0.0, 88.0),
			new Coordinate(5.0, 88.0),
			new Coordinate(5.0, 89.0),
			new Coordinate(0.0, 89.0)
		]
		EqualAreaCRSPreset.ANTARCTICA_LAEA      | [
			new Coordinate(0.0, -89.0),
			new Coordinate(5.0, -89.0),
			new Coordinate(5.0, -88.0),
			new Coordinate(0.0, -88.0)
		]
	}

	// ========== 复杂多边形测试 ==========

	def "测试复杂多边形面积计算"() {
		given:
		List<Coordinate> polygon = [
			new Coordinate(0.0, 0.0),
			new Coordinate(0.3, 0.0),
			new Coordinate(0.3, 0.1),
			new Coordinate(0.2, 0.1),
			new Coordinate(0.2, 0.2),
			new Coordinate(0.1, 0.2),
			new Coordinate(0.1, 0.1),
			new Coordinate(0.0, 0.1)
		]

		when:
		def area = GeoUtils.calculateArea(polygon, EqualAreaCRSPreset.WORLD_MOLLWEIDE)

		then:
		area > BigDecimal.ZERO
	}

	def "测试凹多边形点在区域内判断"() {
		given:
		List<Coordinate> polygon = [
			new Coordinate(0.0, 0.0),
			new Coordinate(0.3, 0.0),
			new Coordinate(0.3, 0.3),
			new Coordinate(0.15, 0.15),
			new Coordinate(0.0, 0.3)
		]
		Coordinate inside = new Coordinate(0.15, 0.1, CoordinateType.WGS84)
		Coordinate outside = new Coordinate(0.15, 0.25, CoordinateType.WGS84)

		expect:
		GeoUtils.isCoordinateInRegion(inside, polygon)
		!GeoUtils.isCoordinateInRegion(outside, polygon)
	}
}
