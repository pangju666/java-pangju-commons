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

package io.github.pangju666.commons.geo.model;

import java.util.List;

/**
 * 坐标聚合结果
 * <p>
 * 坐标聚类操作返回的单个簇数据，包含簇代表质心点、簇内全部原始点位集合。
 * </p>
 *
 * <h3>典型应用场景</h3>
 * <ul>
 *   <li>网格聚合：同一经纬度网格内的点位归并为一簇</li>
 *   <li>半径聚合：球面大圆距离阈值内的点位归并为一簇</li>
 *   <li>地图打点降采样：减少点位数量，优化前端渲染与空间分析性能</li>
 * </ul>
 *
 * <h3>重要说明</h3>
 * <ul>
 *   <li>center：算术平均质心，<b>不是球面质心</b>，跨±180°经线场景结果不可靠</li>
 *   <li>members：原始点位只读列表，由上层聚合方法包装为不可修改集合</li>
 * </ul>
 *
 * @author pangju666
 * @see io.github.pangju666.commons.geo.utils.GeoUtils
 * @since 1.1.0
 */
public class ClusterResult<T extends SpatialPoint> {
	/**
	 * 聚合簇代表点（簇内点位算术平均质心）
	 *
	 * @since 1.1.0
	 */
	private final T center;
	/**
	 * 簇包含的全部原始点位列表（只读）
	 *
	 * @since 1.1.0
	 */
	private final List<T> members;

	public ClusterResult(T center, List<T> members) {
		this.center = center;
		this.members = members;
	}

	/**
	 * 获取该簇内原始点位数量
	 *
	 * @return 簇中点位数
	 * @since 1.1.0
	 */
	public int size() {
		return members.size();
	}

	public T getCenter() {
		return center;
	}

	public List<T> getMembers() {
		return members;
	}
}
