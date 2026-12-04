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

package io.github.pangju666.commons.io.lang;

import net.openhft.hashing.LongHashFunction;
import org.apache.tika.Tika;
import org.apache.tika.mime.MimeTypes;

/**
 * IO相关常量
 * <p>
 * 提供IO操作中常用的常量定义，包括：
 * <ul>
 *   <li><strong>MIME类型前缀</strong>：图像、视频、音频、模型、文本、应用等类型前缀，
 *       用于 MIME 类型的归类判断</li>
 *   <li><strong>摘要相关常量</strong>：默认采样字节数、哈希函数、摘要输出格式与空摘要值，
 *       用于文件快速指纹计算</li>
 *   <li><strong>类型检测单例</strong>：{@link Tika} 与 {@link MimeTypes} 实例，用于文件类型检测</li>
 * </ul>
 * </p>
 *
 * <h3>检测能力选型</h3>
 * <ul>
 *   <li>{@link #getDefaultMimeTypes()}：按文件名扩展名或已声明类型做 MIME 映射，初始化开销较小</li>
 *   <li>{@link #getDefaultTika()}：需读取字节流内容（魔数）探测真实类型时使用，初始化开销较大</li>
 * </ul>
 *
 * @author pangju666
 * @since 1.0.0
 */
public class IOConstants {
	/**
	 * 默认采样字节数
	 *
	 * @since 2.1.0
	 */
	public static final int DEFAULT_SAMPLE_SIZE = 64;
	/**
	 * 默认64 位 xxHash 函数
	 * <p>用于快速计算摘要，兼顾性能与较低碰撞率。</p>
	 *
	 * @since 2.1.0
	 */
	public static final LongHashFunction DEFAULT_HASH_FUNC = LongHashFunction.xx();
	/**
	 * 空摘要固定值
	 *
	 * @since 2.1.0
	 */
	public static final String EMPTY_DIGEST = "0000000000000000";
	/**
	 * 摘要输出格式
	 * <p>使用 16 位十六进制、左侧 0 填充（`%016x`）。</p>
	 *
	 * @since 2.1.0
	 */
	public static final String DIGEST_FORMAT = "%016x";
	/**
	 * 任意文件类型
	 *
	 * @since 1.0.0
	 */
	public static final String ANY_MIME_TYPE = "*/*";
	/**
	 * 图像类型MIME前缀（如："image/png"）
	 *
	 * @since 1.0.0
	 */
	public static final String IMAGE_MIME_TYPE_PREFIX = "image/";
	/**
	 * 视频类型MIME前缀（如："video/mp4"）
	 *
	 * @since 1.0.0
	 */
	public static final String VIDEO_MIME_TYPE_PREFIX = "video/";
	/**
	 * 音频类型MIME前缀（如："audio/mpeg"）
	 *
	 * @since 1.0.0
	 */
	public static final String AUDIO_MIME_TYPE_PREFIX = "audio/";
	/**
	 * 模型类型MIME前缀（如："mode/obj"）
	 *
	 * @since 1.0.0
	 */
	public static final String MODEL_MIME_TYPE_PREFIX = "model/";
	/**
	 * 文本类型MIME前缀（如："text/plain"）
	 *
	 * @since 1.0.0
	 */
	public static final String TEXT_MIME_TYPE_PREFIX = "text/";
	/**
	 * 应用类型MIME前缀（如："application/pdf"）
	 *
	 * @since 1.0.0
	 */
	public static final String APPLICATION_MIME_TYPE_PREFIX = "application/";

	protected IOConstants() {
	}

	/**
	 * 获取线程安全的Tika单例实例
	 *
	 * @return 配置好的Tika实例，用于文件内容类型检测
	 * @since 1.0.0
	 */
	public static Tika getDefaultTika() {
		return DefaultTikaHolder.INSTANCE;
	}

	/**
	 * 获取线程安全的MimeTypes单例实例
	 *
	 * @return 配置好的MimeTypes实例，用于文件MIME类型检测
	 * @throws IllegalStateException 当 MIME 类型定义解析失败时抛出
	 * @since 2.1.0
	 */
	public static MimeTypes getDefaultMimeTypes() {
		return DefaultMimeTypesHolder.INSTANCE;
	}

	/**
	 * Tika 默认实例持有者
	 *
	 * @since 2.1.0
	 */
	private static class DefaultTikaHolder {
		private static final Tika INSTANCE = new Tika();
	}

	/**
	 * MimeTypes 默认实例持有者
	 *
	 * @since 2.1.0
	 */
	private static class DefaultMimeTypesHolder {
		private static final MimeTypes INSTANCE = load();

		private static MimeTypes load() {
			try {
				return MimeTypes.getDefaultMimeTypes();
			} catch (Exception e) {
				throw new IllegalStateException("初始化默认 MimeTypes 失败", e);
			}
		}
	}
}