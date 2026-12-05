package io.github.pangju666.commons.geo.model

import io.github.pangju666.commons.geo.enums.CoordinateType
import spock.lang.Specification
import spock.lang.Unroll

class CoordinateSpec extends Specification {

	// ========== 构造方法测试 ==========

	@Unroll
	def "测试BigDecimal构造方法 - 正常输入"() {
		when:
		Coordinate coord = new Coordinate(new BigDecimal(lng), new BigDecimal(lat), type)

		then:
		coord.getLongitude() == new BigDecimal(lng)
		coord.getLatitude() == new BigDecimal(lat)
		coord.getType() == type

		where:
		lng       | lat      | type
		"116.404" | "39.915" | CoordinateType.WGS84
		"-180.0"  | "-90.0"  | CoordinateType.GCJ02
		"180.0"   | "90.0"   | CoordinateType.CGCS2000
		"0.0"     | "0.0"    | CoordinateType.WGS84
	}

	def "测试BigDecimal构造方法 - null经度抛出异常"() {
		when:
		new Coordinate(null, new BigDecimal("39.915"), CoordinateType.WGS84)

		then:
		NullPointerException e = thrown()
		e.message.contains("longitude")
	}

	def "测试BigDecimal构造方法 - null纬度抛出异常"() {
		when:
		new Coordinate(new BigDecimal("116.404"), null, CoordinateType.WGS84)

		then:
		NullPointerException e = thrown()
		e.message.contains("latitude")
	}

	def "测试BigDecimal构造方法 - null类型抛出异常"() {
		when:
		new Coordinate(new BigDecimal("116.404"), new BigDecimal("39.915"), null)

		then:
		NullPointerException e = thrown()
		e.message.contains("type")
	}

	@Unroll
	def "测试BigDecimal构造方法 - 经度超出范围抛出异常"() {
		when:
		new Coordinate(new BigDecimal(lng), new BigDecimal("39.915"), CoordinateType.WGS84)

		then:
		IllegalArgumentException e = thrown()

		where:
		lng << ["-180.001", "180.001", "-200", "200"]
	}

	@Unroll
	def "测试BigDecimal构造方法 - 纬度超出范围抛出异常"() {
		when:
		new Coordinate(new BigDecimal("116.404"), new BigDecimal(lat), CoordinateType.WGS84)

		then:
		IllegalArgumentException e = thrown()

		where:
		lat << ["-90.001", "90.001", "-100", "100"]
	}

	@Unroll
	def "测试double构造方法(默认WGS84) - 正常输入"() {
		when:
		Coordinate coord = new Coordinate(lng, lat)

		then:
		coord.getLongitude() == BigDecimal.valueOf(lng)
		coord.getLatitude() == BigDecimal.valueOf(lat)
		coord.getType() == CoordinateType.WGS84

		where:
		lng     | lat
		116.404 | 39.915
		-180.0  | -90.0
		180.0   | 90.0
		0.0     | 0.0
	}

	@Unroll
	def "测试double构造方法(指定类型) - 正常输入"() {
		when:
		Coordinate coord = new Coordinate(lng, lat, type)

		then:
		coord.getLongitude() == BigDecimal.valueOf(lng)
		coord.getLatitude() == BigDecimal.valueOf(lat)
		coord.getType() == type

		where:
		lng     | lat    | type
		116.404 | 39.915 | CoordinateType.WGS84
		116.404 | 39.915 | CoordinateType.GCJ02
		116.404 | 39.915 | CoordinateType.CGCS2000
	}

	def "测试double构造方法 - NaN经度抛出异常"() {
		when:
		new Coordinate(Double.NaN, 39.915, CoordinateType.WGS84)

		then:
		IllegalArgumentException e = thrown()
	}

	def "测试double构造方法 - Infinite经度抛出异常"() {
		when:
		new Coordinate(Double.POSITIVE_INFINITY, 39.915, CoordinateType.WGS84)

		then:
		IllegalArgumentException e = thrown()
	}

	def "测试double构造方法 - NaN纬度抛出异常"() {
		when:
		new Coordinate(116.404, Double.NaN, CoordinateType.WGS84)

		then:
		IllegalArgumentException e = thrown()
	}

	@Unroll
	def "测试度分秒构造方法(默认WGS84) - 正常输入"() {
		when:
		Coordinate coord = new Coordinate(lngDMS, latDMS)

		then:
		coord.getType() == CoordinateType.WGS84
		coord.getLongitude().setScale(4, BigDecimal.ROUND_HALF_UP) == new BigDecimal(expectedLng)
		coord.getLatitude().setScale(4, BigDecimal.ROUND_HALF_UP) == new BigDecimal(expectedLat)

		where:
		lngDMS            | latDMS           | expectedLng | expectedLat
		"116°23'29.40\"E" | "39°54'15.12\"N" | "116.3915"  | "39.9042"
		"79°22'59.52\"W"  | "0°0'0.00\"N"    | "-79.3832"  | "0.0000"
		"0°0'0.00\"E"     | "90°0'0.00\"S"   | "0.0000"    | "-90.0000"
	}

	@Unroll
	def "测试度分秒构造方法(指定类型) - 正常输入"() {
		when:
		Coordinate coord = new Coordinate(lngDMS, latDMS, type)

		then:
		coord.getType() == type
		coord.getLongitude().setScale(4, BigDecimal.ROUND_HALF_UP) == new BigDecimal(expectedLng)
		coord.getLatitude().setScale(4, BigDecimal.ROUND_HALF_UP) == new BigDecimal(expectedLat)

		where:
		lngDMS            | latDMS           | type                 | expectedLng | expectedLat
		"116°23'29.40\"E" | "39°54'15.12\"N" | CoordinateType.WGS84 | "116.3915"  | "39.9042"
		"116°23'29.40\"E" | "39°54'15.12\"N" | CoordinateType.GCJ02 | "116.3915"  | "39.9042"
	}

	@Unroll
	def "测试度分秒构造方法 - 非法格式抛出异常"() {
		when:
		new Coordinate(lngDMS, latDMS, CoordinateType.WGS84)

		then:
		IllegalArgumentException e = thrown()

		where:
		lngDMS            | latDMS
		""                | "39°54'15.12\"N"
		"116°23'29.40\"E" | ""
		"invalid"         | "39°54'15.12\"N"
		"116°23'29.40\"E" | "invalid"
		"116°23'29.40"    | "39°54'15.12\"N"  // 缺少方向符
		"116°23'29.40\"X" | "39°54'15.12\"N"  // 无效方向符
	}

	@Unroll
	def "测试度分秒构造方法 - 分或秒大于等于60抛出异常"() {
		when:
		new Coordinate(lngDMS, latDMS, CoordinateType.WGS84)

		then:
		IllegalArgumentException e = thrown()
		e.message.contains("必须小于60")

		where:
		lngDMS            | latDMS
		"116°60'29.40\"E" | "39°54'15.12\"N"  // 分=60
		"116°23'60.40\"E" | "39°54'15.12\"N"  // 秒=60
		"116°23'29.40\"E" | "39°60'15.12\"N"  // 分=60
		"116°23'29.40\"E" | "39°54'60.12\"N"  // 秒=60
	}

	def "测试度分秒构造方法 - null类型抛出异常"() {
		when:
		new Coordinate("116°23'29.40\"E", "39°54'15.12\"N", null)

		then:
		NullPointerException e = thrown()
		e.message.contains("type")
	}

	// ========== 废弃枚举值兼容性测试 ==========

	@Unroll
	def "测试废弃枚举值归一化 - #deprecatedType 归一化为 #expectedType"() {
		when:
		Coordinate coord = new Coordinate(new BigDecimal("116.404"), new BigDecimal("39.915"), deprecatedType)

		then:
		coord.getType() == expectedType

		where:
		deprecatedType        | expectedType
		CoordinateType.WGS_84 | CoordinateType.WGS84
		CoordinateType.GCJ_02 | CoordinateType.GCJ02
	}

	// ========== 度分秒转换测试 ==========

	@Unroll
	def "测试toLongitudeDMS - #lng 应转换为 #expected"() {
		given:
		Coordinate coord = new Coordinate(new BigDecimal(lng), new BigDecimal("39.915"), CoordinateType.WGS84)

		when:
		String result = coord.toLongitudeDMS()

		then:
		result == expected

		where:
		lng        | expected
		"116.3915" | "116°23'29.40\"E"
		"-79.3832" | "79°22'59.52\"W"
		"0.0"      | "0°00'00.00\"E"
		"180.0"    | "180°00'00.00\"E"
		"-180.0"   | "180°00'00.00\"W"
	}

	@Unroll
	def "测试toLatitudeDMS - #lat 应转换为 #expected"() {
		given:
		Coordinate coord = new Coordinate(new BigDecimal("116.404"), new BigDecimal(lat), CoordinateType.WGS84)

		when:
		String result = coord.toLatitudeDMS()

		then:
		result == expected

		where:
		lat        | expected
		"39.9042"  | "39°54'15.12\"N"
		"-79.3832" | "79°22'59.52\"S"
		"0.0"      | "0°00'00.00\"N"
		"90.0"     | "90°00'00.00\"N"
		"-90.0"    | "90°00'00.00\"S"
	}

	@Unroll
	def "测试toLongitudeDMS(自定义小数位) - #fractionDigits 位"() {
		given:
		Coordinate coord = new Coordinate(new BigDecimal("116.3915"), new BigDecimal("39.915"), CoordinateType.WGS84)

		when:
		String result = coord.toLongitudeDMS(fractionDigits)

		then:
		result.contains("116°")
		result.contains("\"E")

		where:
		fractionDigits << [0, 2, 4, 6, 9]
	}

	def "测试toLongitudeDMS - 小数位数超出范围抛出异常"() {
		given:
		Coordinate coord = new Coordinate(new BigDecimal("116.3915"), new BigDecimal("39.915"), CoordinateType.WGS84)

		when:
		coord.toLongitudeDMS(10)

		then:
		IllegalArgumentException e = thrown()
		e.message.contains("秒的小数位数")
	}

	def "测试toLongitudeDMS - 小数位数为负数抛出异常"() {
		given:
		Coordinate coord = new Coordinate(new BigDecimal("116.3915"), new BigDecimal("39.915"), CoordinateType.WGS84)

		when:
		coord.toLongitudeDMS(-1)

		then:
		IllegalArgumentException e = thrown()
		e.message.contains("秒的小数位数")
	}

	def "测试toDMSString - 默认小数位"() {
		given:
		Coordinate coord = new Coordinate(new BigDecimal("116.3915"), new BigDecimal("39.9042"), CoordinateType.WGS84)

		when:
		String result = coord.toDMSString()

		then:
		result == "116°23'29.40\"E,39°54'15.12\"N"
	}

	def "测试toDMSString - 自定义小数位"() {
		given:
		Coordinate coord = new Coordinate(new BigDecimal("116.3915"), new BigDecimal("39.9042"), CoordinateType.WGS84)

		when:
		String result = coord.toDMSString(4)

		then:
		result.contains("116°")
		result.contains("\"E,")
		result.contains("\"N")
	}

	// ========== 坐标系转换测试 ==========

	def "测试toGCJ02 - WGS84转GCJ02中国境内"() {
		given:
		Coordinate wgs84 = new Coordinate(116.3915, 39.9042, CoordinateType.WGS84)

		when:
		Coordinate gcj02 = wgs84.toGCJ02()

		then:
		gcj02.getType() == CoordinateType.GCJ02
		gcj02.getLongitude() != wgs84.getLongitude()
		gcj02.getLatitude() != wgs84.getLatitude()
	}

	def "测试toGCJ02 - WGS84转GCJ02境外不转换"() {
		given:
		Coordinate wgs84 = new Coordinate(-122.4194, 37.7749, CoordinateType.WGS84) // 旧金山

		when:
		Coordinate gcj02 = wgs84.toGCJ02()

		then:
		gcj02.getType() == CoordinateType.GCJ02
		gcj02.getLongitude() == wgs84.getLongitude()
		gcj02.getLatitude() == wgs84.getLatitude()
	}

	def "测试toGCJ02 - GCJ02转GCJ02不变"() {
		given:
		Coordinate gcj02 = new Coordinate(116.3915, 39.9042, CoordinateType.GCJ02)

		when:
		Coordinate result = gcj02.toGCJ02()

		then:
		result.getType() == CoordinateType.GCJ02
		result.getLongitude() == gcj02.getLongitude()
		result.getLatitude() == gcj02.getLatitude()
	}

	def "测试toGCJ02 - CGCS2000转GCJ02中国境内"() {
		given:
		Coordinate cgcs2000 = new Coordinate(116.3915, 39.9042, CoordinateType.CGCS2000)

		when:
		Coordinate gcj02 = cgcs2000.toGCJ02()

		then:
		gcj02.getType() == CoordinateType.GCJ02
		gcj02.getLongitude() != cgcs2000.getLongitude()
		gcj02.getLatitude() != cgcs2000.getLatitude()
	}

	def "测试toWGS84 - WGS84转WGS84不变"() {
		given:
		Coordinate wgs84 = new Coordinate(116.3915, 39.9042, CoordinateType.WGS84)

		when:
		Coordinate result = wgs84.toWGS84()

		then:
		result.getType() == CoordinateType.WGS84
		result.getLongitude() == wgs84.getLongitude()
		result.getLatitude() == wgs84.getLatitude()
	}

	def "测试toWGS84 - GCJ02转WGS84中国境内"() {
		given:
		Coordinate gcj02 = new Coordinate(116.3915, 39.9042, CoordinateType.GCJ02)

		when:
		Coordinate wgs84 = gcj02.toWGS84()

		then:
		wgs84.getType() == CoordinateType.WGS84
		wgs84.getLongitude() != gcj02.getLongitude()
		wgs84.getLatitude() != gcj02.getLatitude()
	}

	def "测试toWGS84 - GCJ02转WGS84境外不转换"() {
		given:
		Coordinate gcj02 = new Coordinate(-122.4194, 37.7749, CoordinateType.GCJ02)

		when:
		Coordinate wgs84 = gcj02.toWGS84()

		then:
		wgs84.getType() == CoordinateType.WGS84
		wgs84.getLongitude() == gcj02.getLongitude()
		wgs84.getLatitude() == gcj02.getLatitude()
	}

	def "测试toWGS84 - CGCS2000转WGS84不变"() {
		given:
		Coordinate cgcs2000 = new Coordinate(116.3915, 39.9042, CoordinateType.CGCS2000)

		when:
		Coordinate wgs84 = cgcs2000.toWGS84()

		then:
		wgs84.getType() == CoordinateType.WGS84
		wgs84.getLongitude() == cgcs2000.getLongitude()
		wgs84.getLatitude() == cgcs2000.getLatitude()
	}

	def "测试toCGCS2000 - WGS84转CGCS2000不变"() {
		given:
		Coordinate wgs84 = new Coordinate(116.3915, 39.9042, CoordinateType.WGS84)

		when:
		Coordinate cgcs2000 = wgs84.toCGCS2000()

		then:
		cgcs2000.getType() == CoordinateType.CGCS2000
		cgcs2000.getLongitude() == wgs84.getLongitude()
		cgcs2000.getLatitude() == wgs84.getLatitude()
	}

	def "测试toCGCS2000 - GCJ02转CGCS2000中国境内"() {
		given:
		Coordinate gcj02 = new Coordinate(116.3915, 39.9042, CoordinateType.GCJ02)

		when:
		Coordinate cgcs2000 = gcj02.toCGCS2000()

		then:
		cgcs2000.getType() == CoordinateType.CGCS2000
		cgcs2000.getLongitude() != gcj02.getLongitude()
		cgcs2000.getLatitude() != gcj02.getLatitude()
	}

	def "测试toCGCS2000 - CGCS2000转CGCS2000不变"() {
		given:
		Coordinate cgcs2000 = new Coordinate(116.3915, 39.9042, CoordinateType.CGCS2000)

		when:
		Coordinate result = cgcs2000.toCGCS2000()

		then:
		result.getType() == CoordinateType.CGCS2000
		result.getLongitude() == cgcs2000.getLongitude()
		result.getLatitude() == cgcs2000.getLatitude()
	}

	def "测试坐标系转换往返 - WGS84 -> GCJ02 -> WGS84"() {
		given:
		Coordinate original = new Coordinate(116.3915, 39.9042, CoordinateType.WGS84)

		when:
		Coordinate gcj02 = original.toGCJ02()
		Coordinate back = gcj02.toWGS84()

		then:
		back.getType() == CoordinateType.WGS84
		(back.getLongitude() - original.getLongitude()).abs() < new BigDecimal("0.000833") // 约50米误差
		(back.getLatitude() - original.getLatitude()).abs() < new BigDecimal("0.000833")
	}

	// ========== 中国边界判断测试 ==========

	def "测试isOutOfChina - 中国境内坐标"() {
		given:
		Coordinate coord = new Coordinate(116.4074, 39.9042, CoordinateType.WGS84) // 北京

		expect:
		!coord.isOutOfChina()
	}

	def "测试isOutOfChina - 中国境外坐标"() {
		given:
		Coordinate coord = new Coordinate(139.6917, 35.6895, CoordinateType.WGS84) // 东京

		expect:
		coord.isOutOfChina()
	}

	def "测试isOutOfChina - 边界附近坐标"() {
		given:
		Coordinate coord = new Coordinate(116.4074, 39.9042, CoordinateType.WGS84)

		when:
		boolean result1 = coord.isOutOfChina(1e-5)  // 约1.1米容差
		boolean result2 = coord.isOutOfChina(1e-3)  // 约111米容差

		then:
		!result1
		!result2
	}

	def "测试isOutOfChina - GCJ02坐标"() {
		given:
		Coordinate coord = new Coordinate(116.4074, 39.9042, CoordinateType.GCJ02)

		expect:
		!coord.isOutOfChina()
	}

	// ========== equals和hashCode测试 ==========

	def "测试equals - 相同坐标"() {
		given:
		Coordinate coord1 = new Coordinate(116.404, 39.915, CoordinateType.WGS84)
		Coordinate coord2 = new Coordinate(116.404, 39.915, CoordinateType.WGS84)

		expect:
		coord1 == coord2
		coord1.equals(coord2)
	}

	def "测试equals - 不同经度"() {
		given:
		Coordinate coord1 = new Coordinate(116.404, 39.915, CoordinateType.WGS84)
		Coordinate coord2 = new Coordinate(116.405, 39.915, CoordinateType.WGS84)

		expect:
		coord1 != coord2
	}

	def "测试equals - 不同纬度"() {
		given:
		Coordinate coord1 = new Coordinate(116.404, 39.915, CoordinateType.WGS84)
		Coordinate coord2 = new Coordinate(116.404, 39.916, CoordinateType.WGS84)

		expect:
		coord1 != coord2
	}

	def "测试equals - 不同类型"() {
		given:
		Coordinate coord1 = new Coordinate(116.404, 39.915, CoordinateType.WGS84)
		Coordinate coord2 = new Coordinate(116.404, 39.915, CoordinateType.GCJ02)

		expect:
		coord1 != coord2
	}

	def "测试equals - null"() {
		given:
		Coordinate coord = new Coordinate(116.404, 39.915, CoordinateType.WGS84)

		expect:
		coord != null
		!coord.equals(null)
	}

	def "测试equals - 不同类型对象"() {
		given:
		Coordinate coord = new Coordinate(116.404, 39.915, CoordinateType.WGS84)

		expect:
		coord != "116.404,39.915"
		!coord.equals("116.404,39.915")
	}

	def "测试hashCode - 相同坐标相同hashCode"() {
		given:
		Coordinate coord1 = new Coordinate(116.404, 39.915, CoordinateType.WGS84)
		Coordinate coord2 = new Coordinate(116.404, 39.915, CoordinateType.WGS84)

		expect:
		coord1.hashCode() == coord2.hashCode()
	}

	def "测试hashCode - 不同坐标不同hashCode"() {
		given:
		Coordinate coord1 = new Coordinate(116.404, 39.915, CoordinateType.WGS84)
		Coordinate coord2 = new Coordinate(116.405, 39.915, CoordinateType.WGS84)

		expect:
		coord1.hashCode() != coord2.hashCode()
	}

	// ========== toString测试 ==========

	def "测试toString - 格式正确"() {
		given:
		Coordinate coord = new Coordinate(new BigDecimal("116.3915"), new BigDecimal("39.9042"), CoordinateType.WGS84)

		when:
		String result = coord.toString()

		then:
		result == "Coordinate[116.3915,39.9042,WGS84]"
	}

	def "测试toString - BigDecimal精度保留"() {
		given:
		Coordinate coord = new Coordinate(new BigDecimal("116.3915123456789"), new BigDecimal("39.9042123456789"), CoordinateType.WGS84)

		when:
		String result = coord.toString()

		then:
		result.contains("116.3915123456789")
		result.contains("39.9042123456789")
	}

	// ========== 边界值测试 ==========

	@Unroll
	def "测试边界值 - 经度#lng 纬度#lat"() {
		when:
		Coordinate coord = new Coordinate(lng, lat, CoordinateType.WGS84)

		then:
		coord.getLongitude() == new BigDecimal(lng)
		coord.getLatitude() == new BigDecimal(lat)

		where:
		lng    | lat
		-180.0 | -90.0
		-180.0 | 90.0
		180.0  | -90.0
		180.0  | 90.0
		0.0    | 0.0
	}

	// ========== 高精度测试 ==========

	def "测试高精度坐标 - BigDecimal精度保留"() {
		given:
		BigDecimal highPrecisionLng = new BigDecimal("116.391512345678901234567890123456789")
		BigDecimal highPrecisionLat = new BigDecimal("39.904212345678901234567890123456789")

		when:
		Coordinate coord = new Coordinate(highPrecisionLng, highPrecisionLat, CoordinateType.WGS84)

		then:
		coord.getLongitude() == highPrecisionLng
		coord.getLatitude() == highPrecisionLat
	}

	// ========== 性能测试 ==========

	def "测试批量构造性能"() {
		when:
		def start = System.currentTimeMillis()
		List<Coordinate> coords = (1..1000).collect {
			new Coordinate(116 + it / 10000.0, 39 + it / 10000.0, CoordinateType.WGS84)
		}
		def duration = System.currentTimeMillis() - start

		then:
		coords.size() == 1000
		duration < 1000 // 1秒内完成1000次构造
	}

	def "测试批量转换性能"() {
		given:
		List<Coordinate> coords = (1..1000).collect {
			new Coordinate(116 + it / 10000.0, 39 + it / 10000.0, CoordinateType.WGS84)
		}

		when:
		def start = System.currentTimeMillis()
		coords.each { it.toGCJ02() }
		def duration = System.currentTimeMillis() - start

		then:
		duration < 2000 // 2秒内完成1000次转换
	}
}
