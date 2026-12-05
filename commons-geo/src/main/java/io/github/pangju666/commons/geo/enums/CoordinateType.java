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

import io.github.pangju666.commons.geo.model.Coordinate;
import io.github.pangju666.commons.geo.utils.CoordinateUtils;

/**
 * 地理坐标系类型枚举
 * <p>
 * 定义项目支持的常用地理坐标系标识，坐标系转换逻辑已迁移至 {@link Coordinate} 实例方法。
 * </p>
 *
 * <h3>坐标系技术规范</h3>
 * <table>
 *   <tr><th>坐标系</th><th>标准</th><th>使用范围</th></tr>
 *   <tr><td>GCJ02</td><td>中国国家测绘加密标准</td><td>中国大陆公开地图服务</td></tr>
 *   <tr><td>WGS84</td><td>国际GNSS大地基准</td><td>全球GPS、原始定位采集数据</td></tr>
 *   <tr><td>CGCS2000</td><td>中国2000国家大地坐标系</td><td>国内测绘基准、高精度定位</td></tr>
 * </table>
 *
 * <h3>典型应用场景</h3>
 * <ul>
 *   <li>地图服务坐标系统一标记、校验</li>
 *   <li>GNSS设备原始坐标识别</li>
 *   <li>多地图平台数据兼容处理</li>
 *   <li>测绘业务坐标系标识</li>
 * </ul>
 *
 * <h3>命名规范说明</h3>
 * <p>本枚举经历了命名规范调整，早期版本使用下划线命名（如 GCJ_02、WGS_84），
 * 新版本采用地理行业通用命名形式（如 GCJ02、WGS84）。
 * 带下划线的旧枚举值已标记为废弃，建议使用新命名版本。</p>
 *
 * @author pangju666
 * @since 1.0.0
 */
@SuppressWarnings("removal")
public enum CoordinateType {
	/**
	 * 国测局坐标系（火星坐标系）
	 * <p>旧命名形式，请使用 {@link #GCJ02}</p>
	 *
	 * @since 1.0.0
	 * @deprecated 请使用 {@link #GCJ02} 代替，遵循地理坐标系统行业命名规范
	 */
	@Deprecated(forRemoval = true, since = "2.1.0")
	GCJ_02,
	/**
	 * 世界大地坐标系 WGS84
	 * <p>旧命名形式，请使用 {@link #WGS84}</p>
	 *
	 * @since 1.0.0
	 * @deprecated 请使用 {@link #WGS84} 代替，遵循地理坐标系统行业命名规范
	 */
	@Deprecated(forRemoval = true, since = "2.1.0")
	WGS_84,
	/**
	 * 世界大地坐标系 WGS84
	 * <p>
	 * 国际通用GNSS基准坐标系，特点：
	 * <ul>
	 *   <li>GPS接收机输出原始坐标默认基准</li>
	 *   <li>通用地理原始数据广泛采用</li>
	 * </ul>
	 * </p>
	 * <h3>注意事项</h3>
	 * <ul>
	 *   <li>与CGCS2000偏差通常在厘米量级，普通业务可近似等价；高精度测绘不可直接等同</li>
	 *   <li>中国大陆对外公开地图展示，需要转换为GCJ02</li>
	 * </ul>
	 * <h3>技术参数</h3>
	 * <ul>
	 *   <li>椭球体长半轴：6378137米</li>
	 *   <li>扁率：1/298.257223563</li>
	 * </ul>
	 *
	 * @since 2.1.0
	 */
	WGS84,
	/**
	 * 国测局坐标系（火星坐标系，GCJ02）
	 * <p>
	 * 中国大陆公开地图强制加密坐标系，特点：
	 * <ul>
	 *   <li>基于WGS84施加非线性偏移加密</li>
	 *   <li>高德、腾讯等国内主流地图服务使用</li>
	 * </ul>
	 * </p>
	 * <h3>注意事项</h3>
	 * <ul>
	 *   <li>相对WGS84存在几十至数百米非线性偏移</li>
	 *   <li>该加密规则仅适用于中国大陆区域，境外不生效</li>
	 * </ul>
	 *
	 * @since 2.1.0
	 */
	GCJ02,
	/**
	 * 2000国家大地坐标系 CGCS2000
	 * <p>
	 * 我国新一代法定大地测绘基准：
	 * <ul>
	 *   <li>与ITRF2000框架对齐</li>
	 *   <li>用于国土、测绘、高精度定位业务</li>
	 * </ul>
	 * </p>
	 * <h3>注意事项</h3>
	 * <ul>
	 *   <li>与WGS84偏差通常在厘米量级；普通GIS场景可近似等同，精密测绘场景必须区分</li>
	 * </ul>
	 * <h3>技术参数</h3>
	 * <ul>
	 *   <li>椭球体长半轴：6378137米</li>
	 *   <li>扁率：1/298.257222101</li>
	 *   <li>参考历元：2000.0</li>
	 * </ul>
	 *
	 * @since 2.1.0
	 */
	CGCS2000;

	/**
	 * 将坐标转为 GCJ02（旧版转换入口）
	 * <p>
	 * 旧实现逻辑：
	 * <ul>
	 *   <li>当前为 WGS_84 / WGS84：执行 WGS84 → GCJ02 加密</li>
	 *   <li>其余类型直接返回原坐标，不做转换</li>
	 * </ul>
	 * </p>
	 *
	 * @param coordinate 待转换坐标，<strong>调用方需自行保证坐标类型与当前枚举匹配</strong>
	 * @return 转换后的 GCJ02 坐标，不会返回 null
	 * @deprecated 此方法已废弃，建议使用 {@link Coordinate#toGCJ02()}
	 * @since 1.0.0
	 */
	@Deprecated(forRemoval = true, since = "2.1.0")
	public Coordinate toGCJ02(final Coordinate coordinate) {
		if (this == CoordinateType.WGS_84 || this == CoordinateType.WGS84) {
			return CoordinateUtils.WGS84ToGCJ02(coordinate);
		}
		return coordinate;
	}

	/**
	 * 将坐标转为 WGS84（旧版转换入口）
	 * <p>
	 * 旧实现逻辑：
	 * <ul>
	 *   <li>当前为 GCJ_02 / GCJ02：执行 GCJ02 → WGS84 解密</li>
	 *   <li>其余类型直接返回原坐标，不做转换</li>
	 * </ul>
	 * </p>
	 *
	 * @param coordinate 待转换坐标，<strong>调用方需自行保证坐标类型与当前枚举匹配</strong>
	 * @return 转换后的 WGS84 坐标，不会返回 null
	 * @deprecated 此方法已废弃，建议使用 {@link Coordinate#toWGS84()}
	 * @since 1.0.0
	 */
	@Deprecated(forRemoval = true, since = "2.1.0")
	public Coordinate toWGS84(final Coordinate coordinate) {
		if (this == CoordinateType.GCJ_02 || this == CoordinateType.GCJ02) {
			return CoordinateUtils.GCJ02ToWGS84(coordinate);
		}
		return coordinate;
	}
}
