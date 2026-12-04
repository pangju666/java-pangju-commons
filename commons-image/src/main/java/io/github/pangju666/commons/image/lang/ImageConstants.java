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

package io.github.pangju666.commons.image.lang;

import javax.imageio.ImageIO;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * 图像处理相关常量
 *
 * <p>
 * 提供图像处理中常用的常量定义与能力探测入口，包括：
 * <ul>
 *   <li><strong>EXIF 方向常量</strong>：正常方向标识值，用于读取图片方向标记后的归一化判断</li>
 *   <li><strong>格式能力常量</strong>：不支持透明通道的图像格式集合，用于有损格式下的背景填充决策</li>
 *   <li><strong>ImageIO 能力探测</strong>：当前运行环境实际可读写的图像格式与 MIME 类型集合</li>
 * </ul>
 * </p>
 *
 * <h3>能力集合是运行时探测结果</h3>
 * <p>
 * 四个 supported 集合由 {@link ImageIO} 的 SPI 注册表探测得到，内容随 JDK 版本
 * 与已注册的 ImageIO 插件（如 TIFF、WebP 编解码器）而变化，<strong>并非固定值</strong>：
 * 同一份代码在不同运行环境下结果可能不同。故本类在首次访问时探测一次并缓存，
 * 调用方不应把其结论固化到持久化数据或跨环境的部署配置中。
 * </p>
 *
 * <h3>Types 与 Formats 的区别</h3>
 * <ul>
 *   <li>{@code ...ImageTypes}：MIME 类型，形如 {@code image/jpeg}，适用于 HTTP 头等标准 MIME 场景</li>
 *   <li>{@code ...ImageFormats}：格式名称，形如 {@code jpg}、{@code JPEG}，适用于文件后缀匹配；
 *       ImageIO 返回的名称本身大小写并不统一，同一格式可能以多种形式并存</li>
 * </ul>
 *
 * @author pangju666
 * @since 1.0.0
 */
public class ImageConstants {
	/**
	 * EXIF正常方向标识值
	 *
	 * @since 1.0.0
	 */
	public static final int NORMAL_EXIF_ORIENTATION = 1;
	/**
	 * 不支持透明通道的图像格式集合
	 *
	 * @see java.awt.image.BufferedImage#TYPE_INT_RGB
	 * @since 1.0.0
	 */
	public static final Set<String> NON_TRANSPARENT_IMAGE_FORMATS = Set.of("jpeg", "jpg", "jpeg-lossless", "bmp", "gif",
		"JPEG", "JPG", "JPEG-LOSSLESS", "BMP", "GIF");

	/**
	 * 获取系统支持的可读取图像MIME类型集合
	 *
	 * @return ImageIO支持的可读取图像MIME类型集合，不可变
	 * @see ImageIO#getReaderMIMETypes()
	 * @since 1.0.0
	 */
	public static Set<String> getSupportedReadImageTypes() {
		return ImageIoSupport.READ_TYPES;
	}

	/**
	 * 获取系统支持的可写入图像MIME类型集合
	 *
	 * @return ImageIO支持的可写入图像MIME类型集合，不可变
	 * @see ImageIO#getWriterMIMETypes()
	 * @since 1.0.0
	 */
	public static Set<String> getSupportedWriteImageTypes() {
		return ImageIoSupport.WRITE_TYPES;
	}

	/**
	 * 获取系统支持的可写入图像格式名称集合
	 *
	 * @return ImageIO支持的可写入图像格式名称集合，不可变
	 * @see ImageIO#getWriterFormatNames()
	 * @since 1.0.0
	 */
	public static Set<String> getSupportedWriteImageFormats() {
		return ImageIoSupport.WRITE_FORMATS;
	}

	/**
	 * 获取系统支持的可读取图像格式名称集合
	 *
	 * @return ImageIO支持的可读取图像格式名称集合，不可变
	 * @see ImageIO#getReaderFormatNames()
	 * @since 1.0.0
	 */
	public static Set<String> getSupportedReadImageFormats() {
		return ImageIoSupport.READ_FORMATS;
	}

	/**
	 * ImageIO 能力集合持有者
	 *
	 * @since 2.1.0
	 */
	private static class ImageIoSupport {
		private static final Set<String> READ_TYPES = toImmutableSet(ImageIO.getReaderMIMETypes());
		private static final Set<String> WRITE_TYPES = toImmutableSet(ImageIO.getWriterMIMETypes());
		private static final Set<String> READ_FORMATS = toImmutableSet(ImageIO.getReaderFormatNames());
		private static final Set<String> WRITE_FORMATS = toImmutableSet(ImageIO.getWriterFormatNames());

		/**
		 * 将数组转为不可变集合
		 *
		 * @param values ImageIO 返回的名称数组
		 * @return 去重后的不可变集合
		 * @since 2.1.0
		 */
		private static Set<String> toImmutableSet(String[] values) {
			return Collections.unmodifiableSet(new HashSet<>(Arrays.asList(values)));
		}
	}
}
