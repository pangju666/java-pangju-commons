package io.github.pangju666.commons.geo.enums


import org.opengis.referencing.operation.MathTransform
import spock.lang.Specification
import spock.lang.Unroll

class EqualAreaCRSPresetSpec extends Specification {
	def "测试wgs84ToCRSTransform方法 - 懒加载"() {
		given:
		EqualAreaCRSPreset preset = EqualAreaCRSPreset.CHINA_ALBERS

		when:
		MathTransform transform1 = preset.wgs84ToCRSTransform()
		MathTransform transform2 = preset.wgs84ToCRSTransform()

		then:
		transform1 != null
		transform1 == transform2 // 应该返回同一个实例（缓存）
	}

	def "测试wgs84ToCRSTransform方法 - 线程安全"() {
		given:
		EqualAreaCRSPreset preset = EqualAreaCRSPreset.CHINA_ALBERS
		int threadCount = 10
		List<MathTransform> results = Collections.synchronizedList(new ArrayList<>())

		when:
		List<Thread> threads = (1..threadCount).collect { i ->
			Thread.start {
				results.add(preset.wgs84ToCRSTransform())
			}
		}
		threads.each { it.join() }

		then:
		results.size() == threadCount
		results.every { it != null }
		results.every { it == results[0] } // 所有线程应该得到同一个实例
	}

	@Unroll
	def "测试wgs84ToCRSTransform方法 - 所有预设都能成功构建"() {
		when:
		MathTransform transform = preset.wgs84ToCRSTransform()

		then:
		transform != null
		transform.sourceDimensions == 2
		transform.targetDimensions == 2

		where:
		preset << EqualAreaCRSPreset.values()
	}

	def "测试crsToWgs84Transform方法 - 懒加载"() {
		given:
		EqualAreaCRSPreset preset = EqualAreaCRSPreset.CHINA_ALBERS

		when:
		MathTransform transform1 = preset.crsToWgs84Transform()
		MathTransform transform2 = preset.crsToWgs84Transform()

		then:
		transform1 != null
		transform1 == transform2 // 应该返回同一个实例（缓存）
	}

	def "测试crsToWgs84Transform方法 - 线程安全"() {
		given:
		EqualAreaCRSPreset preset = EqualAreaCRSPreset.CHINA_ALBERS
		int threadCount = 10
		List<MathTransform> results = Collections.synchronizedList(new ArrayList<>())

		when:
		List<Thread> threads = (1..threadCount).collect { i ->
			Thread.start {
				results.add(preset.crsToWgs84Transform())
			}
		}
		threads.each { it.join() }

		then:
		results.size() == threadCount
		results.every { it != null }
		results.every { it == results[0] } // 所有线程应该得到同一个实例
	}

	@Unroll
	def "测试crsToWgs84Transform方法 - 所有预设都能成功构建"() {
		when:
		MathTransform transform = preset.crsToWgs84Transform()

		then:
		transform != null
		transform.sourceDimensions == 2
		transform.targetDimensions == 2

		where:
		preset << EqualAreaCRSPreset.values()
	}

	def "测试坐标变换 - WGS84到投影坐标系再转回"() {
		given:
		EqualAreaCRSPreset preset = EqualAreaCRSPreset.CHINA_ALBERS
		double[] wgs84Coord = [116.404, 39.915] // 北京坐标
		MathTransform toProjection = preset.wgs84ToCRSTransform()
		MathTransform toWGS84 = preset.crsToWgs84Transform()

		when:
		double[] projected = new double[2]
		toProjection.transform(wgs84Coord, 0, projected, 0, 1)

		double[] backToWGS84 = new double[2]
		toWGS84.transform(projected, 0, backToWGS84, 0, 1)

		then:
		projected[0] != 0
		projected[1] != 0
		Math.abs(backToWGS84[0] - wgs84Coord[0]) < 0.0001 // 误差小于0.0001度
		Math.abs(backToWGS84[1] - wgs84Coord[1]) < 0.0001
	}

	def "测试多重并发访问所有方法"() {
		given:
		EqualAreaCRSPreset preset = EqualAreaCRSPreset.CHINA_ALBERS
		int threadCount = 20
		int iterationsPerThread = 50
		List<Exception> exceptions = Collections.synchronizedList(new ArrayList<>())

		when:
		List<Thread> threads = (1..threadCount).collect {
			Thread.start {
				try {
					iterationsPerThread.times {
						preset.wgs84ToCRSTransform()
						preset.crsToWgs84Transform()
					}
				} catch (Exception e) {
					exceptions.add(e)
				}
			}
		}
		threads.each { it.join() }

		then:
		exceptions.isEmpty()
	}

	def "测试枚举值数量"() {
		expect:
		EqualAreaCRSPreset.values().length == 10
	}

	def "测试枚举值名称"() {
		expect:
		EqualAreaCRSPreset.values()*.name() == [
			"WORLD_MOLLWEIDE",
			"ASIA_ALBERS",
			"CHINA_ALBERS",
			"EUROPE_LAEA",
			"NORTH_AMERICA_ALBERS",
			"SOUTH_AMERICA_ALBERS",
			"AFRICA_SINUSOIDAL",
			"OCEANIA_ALBERS",
			"ARCTIC_LAEA",
			"ANTARCTICA_LAEA"
		]
	}

	@Unroll
	def "测试不同预设的MathTransform互不相同"() {
		given:
		List<MathTransform> transformList = EqualAreaCRSPreset.values().collect { it.wgs84ToCRSTransform() }

		expect:
		transformList.unique().size() == transformList.size()
	}

	def "测试锁对象独立性 - 每个枚举实例有独立锁"() {
		given:
		EqualAreaCRSPreset preset1 = EqualAreaCRSPreset.CHINA_ALBERS
		EqualAreaCRSPreset preset2 = EqualAreaCRSPreset.EUROPE_LAEA

		// 使用反射访问私有锁字段
		def lockField = EqualAreaCRSPreset.getDeclaredField("lock")
		lockField.setAccessible(true)

		when:
		Object lock1 = lockField.get(preset1)
		Object lock2 = lockField.get(preset2)

		then:
		lock1 != null
		lock2 != null
		lock1 != lock2 // 锁对象应该独立
	}
}
