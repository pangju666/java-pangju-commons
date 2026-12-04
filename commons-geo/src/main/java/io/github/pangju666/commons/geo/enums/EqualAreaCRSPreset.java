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

import io.github.pangju666.commons.geo.lang.GeoConstants;
import org.apache.sis.referencing.CRS;
import org.opengis.referencing.crs.CoordinateReferenceSystem;
import org.opengis.referencing.operation.CoordinateOperation;
import org.opengis.referencing.operation.MathTransform;

/**
 * 等积投影CRS预设枚举
 * <p>
 * 定义常用等积投影坐标系，专门用于大区域面积统计和空间分析场景，所有预设均为等积投影，保证面积计算准确性。
 * </p>
 *
 * <h3>核心特性</h3>
 * <ul>
 *   <li><strong>懒加载机制</strong>：{@link CoordinateReferenceSystem} 和 {@link MathTransform} 采用懒加载模式，按需初始化</li>
 *   <li><strong>线程安全</strong>：使用双重检查锁机制确保多线程环境下的安全性</li>
 *   <li><strong>性能优化</strong>：缓存 CRS 实例和坐标变换对象，避免重复创建</li>
 *   <li><strong>等积投影</strong>：所有预设均为等积投影，适合面积统计；角度、形状、距离存在畸变，不适合高精度距离/角度计算</li>
 * </ul>
 *
 * <h3>典型应用场景</h3>
 * <ul>
 *   <li>大区域面积统计（如国家、洲级、极地区域）</li>
 *   <li>等积专题图可视化（保证面积比例正确）</li>
 *   <li>GIS 数据分析和空间统计</li>
 *   <li>跨区域多边形面积换算</li>
 * </ul>
 *
 * <h3>投影类型说明</h3>
 * <p>本枚举提供的预设全部为等积投影：</p>
 * <ul>
 *   <li><strong>Albers 等积圆锥投影</strong>：适合中纬度大陆区域，保持面积不变</li>
 *   <li><strong>Equal Earth 投影</strong>：伪圆柱等积投影，大洲/全球面积统计</li>
 *   <li><strong>Mollweide 投影</strong>：伪圆柱等积投影，全球面积统计</li>
 *   <li><strong>LAEA 兰伯特等积方位投影</strong>：适合半球、极地区域面积统计</li>
 *   <li><strong>Sinusoidal 正弦等积投影</strong>：适合赤道附近大洲区域</li>
 * </ul>
 *
 * @author pangju666
 * @see CoordinateReferenceSystem
 * @see MathTransform
 * @since 2.1.0
 */
public enum EqualAreaCRSPreset {
	/**
	 * 世界摩尔威德等积投影
	 * <p>
	 * 伪圆柱等积投影，适用于全球面积统计和空间可视化。
	 * <ul>
	 *   <li>坐标系编码：EPSG:54009</li>
	 *   <li>适用场景：全球面积统计、世界地图可视化</li>
	 *   <li>特点：保持面积不变，形状有一定失真</li>
	 * </ul>
	 *
	 * @since 2.1.0
	 */
	WORLD_MOLLWEIDE("EPSG:54009"),
	/**
	 * 中国 Albers 等积圆锥投影
	 * <p>
	 * 适用于中国全国范围的面积统计和空间分析。
	 * <ul>
	 *   <li>坐标系编码：ESRI:102025</li>
	 *   <li>适用场景：中国全国面积统计、国土规划</li>
	 *   <li>特点：适合中纬度地区，保持面积不变</li>
	 * </ul>
	 *
	 * @since 2.1.0
	 */
	CHINA_ALBERS("ESRI:102025"),
	/**
	 * 亚洲 Equal Earth 投影
	 * <p>
	 * 适用于亚洲区域的面积计算和空间可视化。
	 * <ul>
	 *   <li>坐标系编码：EPSG:8859</li>
	 *   <li>适用场景：亚洲面积统计、区域空间分析</li>
	 *   <li>特点：等积投影，适合大洲级区域</li>
	 * </ul>
	 *
	 * @since 2.1.0
	 */
	ASIA_EQUAL_EARTH("EPSG:8859"),
	/**
	 * 欧洲 LAEA 投影
	 * <p>
	 * 基于ETRS89坐标系的兰伯特等积方位投影，适用于欧洲区域。
	 * <ul>
	 *   <li>坐标系编码：EPSG:3035</li>
	 *   <li>适用场景：欧洲面积计算、欧盟统计</li>
	 *   <li>特点：适合半球区域，从投影中心保持形状和面积</li>
	 * </ul>
	 *
	 * @since 2.1.0
	 */
	EUROPE_LAEA("EPSG:3035"),
	/**
	 * 北美洲 Albers 等积圆锥投影
	 * <p>
	 * 基于NAD83坐标系的Albers投影，适用于北美洲大陆地区。
	 * <ul>
	 *   <li>坐标系编码：EPSG:5070</li>
	 *   <li>适用场景：北美洲面积统计、美国地理统计</li>
	 *   <li>特点：适合中纬度地区，保持面积不变</li>
	 * </ul>
	 *
	 * @since 2.1.0
	 */
	NORTH_AMERICA_ALBERS("EPSG:5070"),
	/**
	 * 南美洲 Albers 等积圆锥投影
	 * <p>
	 * 适用于南美洲大陆地区的面积统计和空间分析。
	 * <ul>
	 *   <li>坐标系编码：ESRI:102018</li>
	 *   <li>适用场景：南美洲面积统计、区域空间分析</li>
	 *   <li>特点：适合中纬度地区，保持面积不变</li>
	 * </ul>
	 *
	 * @since 2.1.0
	 */
	SOUTH_AMERICA_ALBERS("ESRI:102018"),
	/**
	 * 非洲正弦投影
	 * <p>
	 * 适用于非洲大陆的面积计算和空间可视化。
	 * <ul>
	 *   <li>坐标系编码：ESRI:102011</li>
	 *   <li>适用场景：非洲面积统计、区域空间分析</li>
	 *   <li>特点：等积投影，适合大洲区域</li>
	 * </ul>
	 *
	 * @since 2.1.0
	 */
	AFRICA_SINUSOIDAL("ESRI:102011"),
	/**
	 * 大洋洲 Albers 等积圆锥投影
	 * <p>
	 * 适用于大洋洲大陆地区的面积统计和空间分析。
	 * <ul>
	 *   <li>坐标系编码：ESRI:102017</li>
	 *   <li>适用场景：大洋洲面积统计、澳大利亚地理统计</li>
	 *   <li>特点：适合中纬度地区，保持面积不变</li>
	 * </ul>
	 *
	 * @since 2.1.0
	 */
	OCEANIA_ALBERS("ESRI:102017"),
	/**
	 * 北极点兰伯特等积方位投影（LAEA）
	 * <p>
	 * 适用于北冰洋、北极全域面积统计、极地空间分析。
	 * <ul>
	 *   <li>坐标系编码：ESRI:102016</li>
	 *   <li>适用场景：北极区域面积计算、北半球极地统计</li>
	 *   <li>特点：等积方位投影，保证面积不变；角度形状存在畸变</li>
	 * </ul>
	 *
	 * @since 2.1.0
	 */
	ARCTIC_LAEA("ESRI:102016"),
	/**
	 * 南极洲 南极点兰伯特等积方位投影（LAEA）
	 * <p>
	 * 适用于南极洲全域面积统计、空间分析。
	 * <ul>
	 *   <li>坐标系编码：ESRI:102020</li>
	 *   <li>适用场景：南极洲面积计算、南半球极地空间统计</li>
	 *   <li>特点：等积方位投影，保证面积不变；角度形状存在畸变</li>
	 * </ul>
	 *
	 * @since 2.1.0
	 */
	ANTARCTICA_LAEA("ESRI:102020");

	/**
	 * 坐标系编码
	 *
	 * @since 2.1.0
	 */
	private final String code;
	/**
	 * 私有锁，避免暴露枚举实例作为锁对象
	 *
	 * @since 2.1.0
	 */
	private final Object lock = new Object();
	/**
	 * CRS 缓存，volatile 保证可见性与禁止指令重排序
	 *
	 * @since 2.1.0
	 */
	private volatile CoordinateReferenceSystem crs;
	/**
	 * WGS84 → 本预设 CRS 的坐标变换缓存
	 *
	 * @since 2.1.0
	 */
	private volatile MathTransform wgs84ToCRSTransform;
	/**
	 * 本预设 CRS → WGS84 的坐标变换缓存
	 *
	 * @since 2.1.0
	 */
	private volatile MathTransform crsToWgs84Transform;

	/**
	 * 构造函数，通过坐标系编码创建枚举实例
	 *
	 * @param code 坐标系编码
	 * @since 2.1.0
	 */
	EqualAreaCRSPreset(String code) {
		this.code = code;
	}

	/**
	 * 获取坐标系编码
	 *
	 * @return 坐标系编码，如 EPSG:54009、ESRI:102025 等
	 * @since 2.1.0
	 */
	public String getCode() {
		return code;
	}

	/**
	 * 获取 {@link CoordinateReferenceSystem}（懒加载，线程安全）
	 * <p>
	 * 通过坐标系编码从 Apache SIS 库加载对应的坐标参考系统实例。
	 * 采用双重检查锁机制确保线程安全，避免重复加载。
	 * </p>
	 *
	 * @return 该预设对应的 CRS 实例，不会返回 null
	 * @throws IllegalStateException 当 CRS 加载失败时抛出，通常原因是坐标系编码无效或 SIS 库配置问题
	 * @since 2.1.0
	 */
	public CoordinateReferenceSystem toCRS() {
		CoordinateReferenceSystem local = this.crs;
		if (local == null) {
			synchronized (lock) {
				local = this.crs;
				if (local == null) {
					try {
						local = CRS.forCode(code);
						this.crs = local;
					} catch (Exception e) {
						throw new IllegalStateException(
							"加载坐标系 " + code + " 失败（" + name() + "）", e);
					}
				}
			}
		}
		return local;
	}

	/**
	 * 获取 WGS84 → 本预设 CRS 的{@link MathTransform}（懒加载，线程安全）
	 * <p>
	 * 用于把 WGS84 经纬度坐标（度）转换为该投影坐标系的平面坐标（米）。
	 * 采用双重检查锁机制确保线程安全，避免重复构建变换对象。
	 * </p>
	 *
	 * <h3>使用示例</h3>
	 * <pre>{@code
	 * // 把 GPS 采集的经纬度投到 CHINA_ALBERS 上做面积计算
	 * MathTransform transform = ProjectedCRSPreset.CHINA_ALBERS.wgs84ToCRSTransform();
	 * double[] source = {longitude, latitude};
	 * double[] target = new double[2];
	 * transform.transform(source, 0, target, 0, 1);
	 * // target[0], target[1] 即为投影坐标系的平面坐标（米）
	 * }</pre>
	 *
	 * @return WGS84 → 本预设 CRS 的 {@link MathTransform}，不会返回 null
	 * @throws IllegalStateException 当坐标变换构建失败时抛出，通常原因是坐标系不支持转换或参数配置错误
	 * @since 2.1.0
	 */
	public MathTransform wgs84ToCRSTransform() {
		MathTransform local = this.wgs84ToCRSTransform;
		if (local == null) {
			synchronized (lock) {
				local = this.wgs84ToCRSTransform;
				if (local == null) {
					try {
						CoordinateOperation op = CRS.findOperation(
							GeoConstants.getWGS84CRS(), toCRS(), null);
						if (op == null) {
							throw new IllegalStateException(
								"未找到 WGS84 → " + code + " 的坐标操作（" + name() + "）");
						}
						local = op.getMathTransform();
						this.wgs84ToCRSTransform = local;
					} catch (Exception e) {
						throw new IllegalStateException(
							"构建 WGS84 → " + code + " 变换失败（" + name() + "）", e);
					}
				}
			}
		}
		return local;
	}

	/**
	 * 获取本预设 CRS → WGS84 的{@link MathTransform}（懒加载，线程安全）
	 * <p>
	 * 用于把该投影坐标系的平面坐标（米）反算回 WGS84 经纬度坐标（度）。
	 * 采用双重检查锁机制确保线程安全，避免重复构建变换对象。
	 * </p>
	 *
	 * <h3>使用示例</h3>
	 * <pre>{@code
	 * // 把投影坐标系的平面坐标反算回经纬度
	 * MathTransform transform = ProjectedCRSPreset.CHINA_ALBERS.crsToWgs84Transform();
	 * double[] source = {x, y};  // 投影坐标系的平面坐标（米）
	 * double[] target = new double[2];
	 * transform.transform(source, 0, target, 0, 1);
	 * // target[0], target[1] 即为 WGS84 经纬度坐标（度）
	 * }</pre>
	 *
	 * @return 本预设 CRS → WGS84 的 {@link MathTransform}，不会返回 null
	 * @throws IllegalStateException 当坐标变换构建失败时抛出，通常原因是坐标系不支持转换或参数配置错误
	 * @since 2.1.0
	 */
	public MathTransform crsToWgs84Transform() {
		MathTransform local = this.crsToWgs84Transform;
		if (local == null) {
			synchronized (lock) {
				local = this.crsToWgs84Transform;
				if (local == null) {
					try {
						CoordinateOperation op = CRS.findOperation(
							toCRS(), GeoConstants.getWGS84CRS(), null);
						if (op == null) {
							throw new IllegalStateException(
								"未找到 " + code + " → WGS84 的坐标操作（" + name() + "）");
						}
						local = op.getMathTransform();
						this.crsToWgs84Transform = local;
					} catch (Exception e) {
						throw new IllegalStateException(
							"构建 " + code + " → WGS84 变换失败（" + name() + "）", e);
					}
				}
			}
		}
		return local;
	}
}
