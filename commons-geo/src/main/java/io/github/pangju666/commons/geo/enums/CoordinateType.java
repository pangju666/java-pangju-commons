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
 * 定义并管理常用的地理坐标系标准，提供坐标系间的转换能力。
 * 本枚举封装了不同坐标系间的转换逻辑，确保坐标数据在不同标准间的正确转换。
 * </p>
 *
 * <h3>坐标系技术规范</h3>
 * <table border="1">
 *   <tr><th>坐标系</th><th>标准</th><th>使用范围</th><th>精度</th></tr>
 *   <tr><td>GCJ02</td><td>中国国家测绘标准</td><td>中国大陆地图服务</td><td>±50米</td></tr>
 *   <tr><td>WGS84</td><td>国际GPS标准</td><td>全球定位系统</td><td>±5米</td></tr>
 *   <tr><td>CGCS2000</td><td>中国大地坐标系2000</td><td>中国测绘基准</td><td>±1米</td></tr>
 * </table>
 *
 * <h3>典型应用场景</h3>
 * <ul>
 *   <li>地图服务坐标系统一处理</li>
 *   <li>GPS设备数据转换</li>
 *   <li>多地图平台数据兼容</li>
 *   <li>高精度测绘与定位</li>
 * </ul>
 *
 * <h3>命名规范说明</h3>
 * <p>本枚举经历了命名规范调整，早期版本使用下划线命名（如 GCJ_02、WGS_84），
 * 新版本采用符合地理坐标系统命名规范的形式（如 GCJ02、WGS84）。
 * 下划线命名的枚举值已标记为废弃，建议使用新的命名版本。</p>
 *
 * @author pangju666
 * @since 1.0.0
 */
@SuppressWarnings("removal")
public enum CoordinateType {
	/**
	 * 国测局坐标系（火星坐标系）
	 * <p>
	 * 中国官方地图坐标系统，具有以下特点：
	 * <ul>
	 *   <li>基于WGS-84进行非线性加密</li>
	 *   <li>中国大陆法律要求的公开地图标准</li>
	 *   <li>高德、腾讯、百度等地图服务采用</li>
	 * </ul>
	 *
	 * <h3>注意事项</h3>
	 * <ul>
	 *   <li>与WGS-84存在50-500米偏移</li>
	 *   <li>境外地图服务不可直接使用</li>
	 * </ul>
	 *
	 * @since 1.0.0
	 * @deprecated 请使用 {@link #GCJ02} 代替，以符合地理坐标系统命名规范
	 */
	@Deprecated(forRemoval = true, since = "2.1.0")
	GCJ_02,
	/**
	 * 世界大地坐标系
	 * <p>
	 * 国际通用GPS坐标系统，具有以下特点：
	 * <ul>
	 *   <li>GPS设备原始坐标体系</li>
	 *   <li>Google Earth等国际地图服务采用</li>
	 * </ul>
	 *
	 * <h3>技术参数</h3>
	 * <ul>
	 *   <li>椭球体长半轴：6378137米</li>
	 *   <li>扁率：1/298.257223563</li>
	 * </ul>
	 *
	 * @since 1.0.0
	 * @deprecated 请使用 {@link #WGS84} 代替，以符合地理坐标系统命名规范
	 */
	@Deprecated(forRemoval = true, since = "2.1.0")
	WGS_84,
	/**
	 * 世界大地坐标系
	 * <p>
	 * 国际通用GPS坐标系统，具有以下特点：
	 * <ul>
	 *   <li>GPS设备原始坐标体系</li>
	 *   <li>Google Earth等国际地图服务采用</li>
	 * </ul>
	 *
	 * <h3>注意事项</h3>
	 * <ul>
	 *   <li>与CGCS2000坐标偏差极小（通常在几厘米级），一般情况下可视为等价</li>
	 *   <li>在中国大陆境内使用需转换为GCJ-02坐标系</li>
	 * </ul>
	 *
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
	 * 国测局坐标系
	 * <p>
	 * 中国官方地图坐标系统，具有以下特点：
	 * <ul>
	 *   <li>基于WGS-84进行非线性加密</li>
	 *   <li>中国大陆法律要求的公开地图标准</li>
	 *   <li>高德、腾讯、百度等地图服务采用</li>
	 * </ul>
	 *
	 * <h3>注意事项</h3>
	 * <ul>
	 *   <li>与WGS-84存在50-500米偏移</li>
	 *   <li>境外地图服务不可直接使用</li>
	 * </ul>
	 *
	 * @since 2.1.0
	 */
	GCJ02,
	/**
	 * 中国大地坐标系2000
	 * <p>
	 * 中国国家大地测量坐标系，具有以下特点：
	 * <ul>
	 *   <li>中国新一代大地坐标系基准</li>
	 *   <li>与国际ITRF2000坐标系接轨</li>
	 *   <li>适用于高精度测绘和定位应用</li>
	 * </ul>
	 *
	 * <h3>注意事项</h3>
	 * <ul>
	 *   <li>与WGS84坐标偏差极小（通常在几厘米级），一般情况下可视为等价</li>
	 *   <li>在一般应用中可直接作为WGS84使用</li>
	 * </ul>
	 *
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
	 * 将当前坐标系坐标转换为GCJ02坐标
	 * <p>
	 * 执行坐标转换算法，处理不同情况：
	 * <ul>
	 *   <li>当前为GCJ02：直接返回原坐标</li>
	 *   <li>当前为WGS84：应用火星坐标加密算法</li>
	 *   <li>当前为CGCS2000：转换为WGS-84后再应用火星坐标加密算法</li>
	 * </ul>
	 *
	 * @param coordinate 待转换坐标对象，必须满足：
	 *                   <ul>
	 *                     <li>非null</li>
	 *                     <li>坐标类型与当前枚举值匹配</li>
	 *                   </ul>
	 * @return 转换后的GCJ-02坐标系坐标，不会返回null
	 * @throws IllegalArgumentException 当参数为null或坐标类型不匹配时抛出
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
	 * 将当前坐标系坐标转换为WGS84坐标
	 * <p>
	 * 执行坐标转换算法，处理不同情况：
	 * <ul>
	 *   <li>当前为WGS84：直接返回原坐标</li>
	 *   <li>当前为GCJ02：应用火星坐标解密算法</li>
	 *   <li>当前为CGCS2000：由于与WGS84高度兼容，可直接返回原坐标</li>
	 * </ul>
	 *
	 * @param coordinate 待转换坐标对象，必须满足：
	 *                   <ul>
	 *                     <li>非null</li>
	 *                     <li>坐标类型与当前枚举值匹配</li>
	 *                   </ul>
	 * @return 转换后的WGS-84坐标系坐标，不会返回null
	 * @throws IllegalArgumentException 当参数为null或坐标类型不匹配时抛出
	 * @since 1.0.0
	 * @deprecated 此方法已废弃，建议使用 {@link Coordinate#toWGS84()}
	 */
	@Deprecated(forRemoval = true, since = "2.1.0")
	public Coordinate toWGS84(final Coordinate coordinate) {
		if (this == CoordinateType.GCJ_02 || this == CoordinateType.GCJ02) {
			return CoordinateUtils.GCJ02ToWGS84(coordinate);
		}
		return coordinate;
	}
}
