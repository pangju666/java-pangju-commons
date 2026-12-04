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
 * 表示坐标聚合操作的结果，包含一个簇的代表点和构成该簇的所有原始坐标。
 * </p>
 *
 * <h3>典型应用场景</h3>
 * <ul>
 *   <li>网格聚合：同一网格内的坐标归并成一个代表点</li>
 *   <li>半径聚合：指定半径内的坐标归并成一个代表点</li>
 *   <li>数据降采样：减少点数量，提高渲染和分析性能</li>
 * </ul>
 *
 * @param center  聚合代表点（簇内所有点的质心）
 * @param members 构成该簇的原始坐标列表
 * @author pangju666
 * @since 2.1.0
 */
public record ClusterResult(Coordinate center, List<Coordinate> members) {
	/**
	 * 获取该簇包含的原始点数量
	 *
	 * @return 原始点数量
	 * @since 2.1.0
	 */
	public int size() {
		return members.size();
	}
}
