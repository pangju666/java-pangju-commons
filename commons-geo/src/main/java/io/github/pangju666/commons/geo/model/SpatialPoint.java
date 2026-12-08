/*
 *   Copyright 2026 pangju666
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
import io.github.pangju666.commons.geo.utils.GeoUtils;

import java.math.BigDecimal;

/**
 * 空间点位接口，定义经纬度坐标访问能力
 * <p>
 * 提供经度、纬度获取方法，附带坐标系类型默认实现。
 * 供 {@link GeoUtils} 的空间聚合方法统一读取点位信息。
 * </p>
 *
 * @author pangju666
 * @see Coordinate
 * @see CoordinateType
 * @see GeoUtils
 * @since 2.1.0
 */
public interface SpatialPoint {
	/**
	 * 获取经度
	 *
	 * @return 经度，单位：度
	 * @since 2.1.0
	 */
	BigDecimal getLongitude();

	/**
	 * 获取纬度
	 *
	 * @return 纬度，单位：度
	 * @since 2.1.0
	 */
	BigDecimal getLatitude();

	/**
	 * 获取坐标坐标系类型，默认 WGS84
	 *
	 * @return 坐标系类型
	 * @since 2.1.0
	 */
	default CoordinateType getType() {
		return CoordinateType.WGS84;
	}
}
