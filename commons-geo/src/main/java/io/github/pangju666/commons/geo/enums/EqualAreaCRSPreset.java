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
package io.github.pangju666.commons.geo.enums;

import org.apache.sis.referencing.operation.transform.DefaultMathTransformFactory;
import org.apache.sis.referencing.operation.transform.MathTransformBuilder;
import org.apache.sis.referencing.operation.transform.MathTransforms;
import org.opengis.parameter.ParameterValueGroup;
import org.opengis.referencing.operation.MathTransform;
import org.opengis.referencing.operation.TransformException;
import org.opengis.util.FactoryException;

/**
 * 等积投影变换预设枚举
 * <p>
 * 专门用于<strong>多边形面积计算</strong>，提供各大洲、全球、极地场景的等积投影坐标变换。
 * <b>全部采用原始投影参数通过SIS公开Builder API直接构造{@link MathTransform}</b>。
 * 全部为等积投影，保证投影后面积数值准确；角度、形状、距离会发生畸变，不适合距离、缓冲区分析。
 * </p>
 * <p>
 * <b>重要约束：</b>
 * <ul>
 * <li>本枚举仅生成纯数学{@link MathTransform}，<strong>不产生完整{@link org.opengis.referencing.crs.CoordinateReferenceSystem}对象</strong>，不可直接用于CRS‑to‑CRS完整操作链路；</li>
 * <li>正向变换输入数组顺序：[longitude经度, latitude纬度]（单位度）；输出 [Easting东向, Northing北向]（单位米）；</li>
 * <li>每一个投影预设都存在有效地理适用范围，输入坐标超出范围会产生NaN或无穷大；调用方需要保证坐标落在投影适用区域；</li>
 * <li>虽然同时提供逆变换方法，但本类设计目标为面积计算，<strong>不推荐作为通用经纬度‑投影坐标转换工具</strong>，通用坐标转换优先使用{@link org.apache.sis.referencing.CRS#findOperation}。</li>
 * </ul>
 * </p>
 *
 * <h3>核心特性</h3>
 * <ul>
 *   <li><strong>懒加载机制</strong>：{@link MathTransform} 按需初始化</li>
 *   <li><strong>线程安全</strong>：双重检查锁，每个枚举实例持有独立锁对象</li>
 *   <li><strong>性能优化</strong>：缓存正向、逆向变换实例，避免重复构建</li>
 * </ul>
 *
 * <h3>典型应用场景</h3>
 * <ul>
 *   <li>国家 / 大洲 / 极地多边形面积统计</li>
 *   <li>等积专题图辅助计算</li>
 *   <li>跨区域面积换算</li>
 * </ul>
 *
 * @author pangju666
 * @see MathTransform
 * @since 2.1.0
 */
public enum EqualAreaCRSPreset {
	/**
	 * 世界摩尔威德等积投影(Mollweide EPSG:54009)
	 * <p>
	 * 伪圆柱等积投影，适用于全球面积统计。
	 * <ul>
	 *   <li>原始参考：EPSG:54009</li>
	 *   <li>适用场景：全球多边形面积统计</li>
	 *   <li>特点：等积；形状畸变明显</li>
	 * </ul>
	 *
	 * @since 2.1.0
	 */
	WORLD_MOLLWEIDE(
		"EPSG:9809",
		6378137.0, 298.257223563,
		0.0, 0.0,
		Double.NaN, Double.NaN,
		0.0, 0.0
	),

	/**
	 * 亚洲 Albers 等积圆锥投影(WGS84椭球)
	 * <p>
	 * 适用于亚洲大陆面积统计（参考ESRI:102023参数）。
	 * <ul>
	 *   <li>适用场景：亚洲区域多边形面积计算</li>
	 *   <li>特点：中纬度适配，保持面积不变</li>
	 * </ul>
	 *
	 * @since 2.1.0
	 */
	ASIA_ALBERS(
		"EPSG:9822",
		6378137.0, 298.257223563,
		105.0, 0.0,
		15.0, 55.0,
		0.0, 0.0
	),

	/**
	 * 中国 Albers 等积圆锥投影（CGCS2000椭球）
	 * <p>
	 * 适用于中国全国范围面积统计（参考ESRI:102025）。
	 * <ul>
	 *   <li>适用场景：中国国土、行政区面积计算</li>
	 *   <li>特点：中纬度适配，基准椭球CGCS2000，保持面积不变</li>
	 * </ul>
	 *
	 * @since 2.1.0
	 */
	CHINA_ALBERS(
		"EPSG:9822",
		6378137.0, 298.257222101,
		105.0, 0.0,
		25.0, 47.0,
		0.0, 0.0
	),

	/**
	 * 欧洲 LAEA 兰伯特等积方位投影（ETRS89椭球 EPSG:3035）
	 * <p>
	 * 适用于欧洲区域面积统计。
	 * <ul>
	 *   <li>原始参考：EPSG:3035；伪东偏移4321000，伪北偏移3210000</li>
	 *   <li>适用场景：欧洲、欧盟范围面积计算</li>
	 *   <li>特点：兰伯特等积方位投影，保持面积不变</li>
	 * </ul>
	 *
	 * @since 2.1.0
	 */
	EUROPE_LAEA(
		"EPSG:9820",
		6378137.0, 298.257222101,
		10.0, 52.0,
		Double.NaN, Double.NaN,
		4321000.0, 3210000.0
	),

	/**
	 * 北美洲 Albers 等积圆锥投影(GRS80/NAD83椭球，EPSG:5070)
	 * <p>
	 * 适用于北美洲大陆面积统计。
	 * <ul>
	 *   <li>原始参考：EPSG:5070</li>
	 *   <li>适用场景：北美洲行政区面积计算</li>
	 *   <li>特点：中纬度适配，保持面积不变</li>
	 * </ul>
	 *
	 * @since 2.1.0
	 */
	NORTH_AMERICA_ALBERS(
		"EPSG:9822",
		6378137.0, 298.257222101,
		-96.0, 23.0,
		29.5, 45.5,
		0.0, 0.0
	),

	/**
	 * 南美洲 Albers 等积圆锥投影(WGS84椭球)
	 * <p>
	 * 适用于南美洲大陆面积统计，参考ESRI:102018。
	 * <ul>
	 *   <li>适用场景：南美洲行政区面积计算</li>
	 *   <li>特点：中纬度适配，保持面积不变</li>
	 * </ul>
	 *
	 * @since 2.1.0
	 */
	SOUTH_AMERICA_ALBERS(
		"EPSG:9822",
		6378137.0, 298.257223563,
		-60.0, -12.0,
		-5.0, -42.0,
		0.0, 0.0
	),

	/**
	 * 非洲正弦等积投影(WGS84椭球)
	 * <p>
	 * 适用于非洲大陆面积统计，参考ESRI:102011。
	 * <ul>
	 *   <li>适用场景：非洲区域面积计算</li>
	 *   <li>特点：适合赤道附近大洲，等积</li>
	 * </ul>
	 *
	 * @since 2.1.0
	 */
	AFRICA_SINUSOIDAL(
		"EPSG:9808",
		6378137.0, 298.257223563,
		20.0, 0.0,
		Double.NaN, Double.NaN,
		0.0, 0.0
	),

	/**
	 * 大洋洲 Albers 等积圆锥投影(WGS84椭球)
	 * <p>
	 * 适用于大洋洲大陆面积统计，参考ESRI:102017。
	 * <ul>
	 *   <li>适用场景：大洋洲、澳大利亚面积计算</li>
	 *   <li>特点：中纬度适配，保持面积不变</li>
	 * </ul>
	 *
	 * @since 2.1.0
	 */
	OCEANIA_ALBERS(
		"EPSG:9822",
		6378137.0, 298.257223563,
		135.0, -20.0,
		-18.0, -36.0,
		0.0, 0.0
	),

	/**
	 * 北极点 LAEA 兰伯特等积方位投影(WGS84椭球)
	 * <p>
	 * 适用于北极、北冰洋区域面积统计，参考ESRI:102016。
	 * <ul>
	 *   <li>适用场景：北极极地面积计算</li>
	 *   <li>特点：极地适配，等积</li>
	 * </ul>
	 *
	 * @since 2.1.0
	 */
	ARCTIC_LAEA(
		"EPSG:9820",
		6378137.0, 298.257223563,
		0.0, 90.0,
		Double.NaN, Double.NaN,
		0.0, 0.0
	),

	/**
	 * 南极点 LAEA 兰伯特等积方位投影
	 * <p>
	 * 适用于南极洲全域面积统计。
	 * <ul>
	 *   <li>原始参考：ESRI:102019 南极LAEA（WGS84椭球）</li>
	 *   <li>适用场景：南极洲极地面积计算</li>
	 *   <li>特点：极地适配，等积</li>
	 * </ul>
	 *
	 * @since 2.1.0
	 */
	ANTARCTICA_LAEA(
		"EPSG:9820",
		6378137.0, 298.257223563,
		0.0, -90.0,
		Double.NaN, Double.NaN,
		0.0, 0.0
	);

	/**
	 * SIS投影运算方法ID，如 EPSG:9822 / EPSG:9820 / EPSG:9809 / EPSG:9808
	 *
	 * @since 2.1.0
	 */
	private final String methodId;
	/**
	 * 椭球长半轴，单位米
	 *
	 * @since 2.1.0
	 */
	private final double semiMajor;
	/**
	 * 椭球扁率倒数 1/f
	 *
	 * @since 2.1.0
	 */
	private final double invF;
	/**
	 * 投影中央经线（度）longitude_of_center / central_meridian
	 *
	 */
	private final double lon0;
	/**
	 * 投影原点纬度（度）latitude_of_center / latitude_of_origin
	 *
	 * @since 2.1.0
	 */
	private final double lat0;
	/**
	 * 第一标准纬线（度），不使用填{@link Double#NaN}
	 *
	 * @since 2.1.0
	 */
	private final double stdPar1;
	/**
	 * 第二标准纬线（度），不使用填{@link Double#NaN}
	 *
	 * @since 2.1.0
	 */
	private final double stdPar2;
	/**
	 * 伪东偏移 false‑easting，单位米
	 *
	 * @since 2.1.0
	 */
	private final double falseEasting;
	/** 伪北偏移 false‑northing，单位米
	 *
	 * @since 2.1.0
	 */
	private final double falseNorthing;

	/**
	 * 每个枚举实例独立锁对象，用于双重检查锁懒加载
	 *
	 * @since 2.1.0
	 */
	private final Object lock = new Object();
	/**
	 * 缓存 WGS84 → 投影平面 正向变换实例，volatile 保证双重检查锁可见性
	 *
	 * @since 2.1.0
	 */
	private volatile MathTransform wgs84ToTarget;
	/**
	 * 缓存 投影平面 → WGS84 逆变换实例，volatile 保证双重检查锁可见性
	 *
	 * @since 2.1.0
	 */
	private volatile MathTransform targetToWgs84;

	/**
	 * 等积投影预设枚举构造器
	 *
	 * @param methodId       SIS投影运算方法ID(EPSG:9822/9820/9809/9808)
	 * @param semiMajor      椭球长半轴，单位米
	 * @param invF           椭球扁率倒数 1/f
	 * @param lon0           中央经线，单位度
	 * @param lat0           原点纬度，单位度
	 * @param stdPar1        第一标准纬线；无则传入{@link Double#NaN}，单位度
	 * @param stdPar2        第二标准纬线；无则传入{@link Double#NaN}，单位度
	 * @param falseEasting   伪东偏移，单位米
	 * @param falseNorthing  伪北偏移，单位米
	 * @since 2.1.0
	 */
	EqualAreaCRSPreset(String methodId,
					   double semiMajor, double invF,
					   double lon0, double lat0,
					   double stdPar1, double stdPar2,
					   double falseEasting, double falseNorthing) {
		this.methodId = methodId;
		this.semiMajor = semiMajor;
		this.invF = invF;
		this.lon0 = lon0;
		this.lat0 = lat0;
		this.stdPar1 = stdPar1;
		this.stdPar2 = stdPar2;
		this.falseEasting = falseEasting;
		this.falseNorthing = falseNorthing;
	}

	/**
	 * 获取WGS84经纬度 → 当前等积投影平面坐标变换对象
	 * <p>
	 * <b>此为纯数学投影变换，不绑定任何CRS元数据。</b>
	 * 输入double数组顺序：{longitude经度, latitude纬度}，单位度。
	 * 输出：投影平面 [Easting, Northing]，单位米，适合JTS多边形面积计算。
	 * </p>
	 *
	 * <h3>使用示例</h3>
	 * <pre>{@code
	 * MathTransform transform = EqualAreaCRSPreset.CHINA_ALBERS.wgs84ToCRSTransform();
	 * double[] source = {longitude, latitude};
	 * double[] target = new double[2];
	 * transform.transform(source, 0, target, 0, 1);
	 * // target[0], target[1] 为投影平面坐标，单位米
	 * }</pre>
	 *
	 * @return 正向变换实例，非null
	 * @throws IllegalStateException 构建变换失败时抛出
	 * @since 2.1.0
	 */
	public MathTransform wgs84ToCRSTransform() {
		MathTransform local = this.wgs84ToTarget;
		if (local == null) {
			synchronized (lock) {
				local = this.wgs84ToTarget;
				if (local == null) {
					try {
						final double semiMinor = semiMajor * (1.0 - 1.0 / invF);
						DefaultMathTransformFactory factory = DefaultMathTransformFactory.provider();
						MathTransformBuilder builder = factory.builder(methodId);
						ParameterValueGroup parameterValueGroup = builder.parameters();

						parameterValueGroup.parameter("semi_major").setValue(semiMajor);
						parameterValueGroup.parameter("semi_minor").setValue(semiMinor);

						switch (methodId) {
							case "EPSG:9822":
								parameterValueGroup.parameter("longitude_of_center").setValue(lon0);
								parameterValueGroup.parameter("latitude_of_center").setValue(lat0);
								if (!Double.isNaN(stdPar1)) {
									parameterValueGroup.parameter("standard_parallel_1").setValue(stdPar1);
								}
								if (!Double.isNaN(stdPar2)) {
									parameterValueGroup.parameter("standard_parallel_2").setValue(stdPar2);
								}
								break;
							case "EPSG:9820":
								parameterValueGroup.parameter("longitude_of_center").setValue(lon0);
								parameterValueGroup.parameter("latitude_of_center").setValue(lat0);
								break;
							case "EPSG:9809":
								parameterValueGroup.parameter("central_meridian").setValue(lon0);
								parameterValueGroup.parameter("latitude_of_origin").setValue(lat0);
								break;
							case "EPSG:9808":
								parameterValueGroup.parameter("central_meridian").setValue(lon0);
								break;
							default:
								throw new IllegalStateException("不支持的投影 methodId：" + methodId);
						}

						MathTransform projTransform = builder.create();
						if (falseEasting != 0.0 || falseNorthing != 0.0) {
							MathTransform shift = MathTransforms.translation(falseEasting, falseNorthing);
							local = MathTransforms.concatenate(projTransform, shift);
						} else {
							local = projTransform;
						}
						this.wgs84ToTarget = local;
					} catch (FactoryException e) {
						throw new IllegalStateException("构建 WGS84 → " + name() + " 投影变换失败", e);
					}
				}
			}
		}
		return local;
	}

	/**
	 * 获取当前等积投影平面坐标 → WGS84经纬度逆变换对象
	 * <p>
	 * 输入投影平面[Easting,Northing](米)；输出数组顺序：{longitude经度, latitude纬度}（单位度）。
	 * </p>
	 *
	 * <h3>使用示例</h3>
	 * <pre>{@code
	 * MathTransform transform = EqualAreaCRSPreset.CHINA_ALBERS.crsToWgs84Transform();
	 * double[] source = {x, y};
	 * double[] target = new double[2];
	 * transform.transform(source, 0, target, 0, 1);
	 * // target[0]=经度，target[1]=纬度，单位度
	 * }</pre>
	 *
	 * @return 逆变换实例，非null
	 * @throws IllegalStateException 构建逆变换失败时抛出
	 * @since 2.1.0
	 */
	public MathTransform crsToWgs84Transform() {
		MathTransform local = this.targetToWgs84;
		if (local == null) {
			synchronized (lock) {
				local = this.targetToWgs84;
				if (local == null) {
					try {
						MathTransform forward = wgs84ToCRSTransform();
						local = forward.inverse();
						this.targetToWgs84 = local;
					} catch (TransformException e) {
						throw new IllegalStateException("构建 " + name() + " → WGS84 逆投影变换失败", e);
					}
				}
			}
		}
		return local;
	}
}