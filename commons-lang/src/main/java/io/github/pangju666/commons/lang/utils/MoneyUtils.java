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

package io.github.pangju666.commons.lang.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import java.util.Objects;

/**
 * MoneyUtils是一个金额工具类，提供：
 * <ul>
 *     <li>金额格式化（带千位分隔符，保留两位小数）</li>
 *     <li>阿拉伯数字金额转中文大写金额（支持负数、小数、亿级及以上单位）</li>
 * </ul>
 *
 * <p>创意来自ruoyi</p>
 *
 * <p>示例：</p>
 * <pre>{@code
 * MoneyUtils.format(new BigDecimal("1234567.89"));
 * // 输出: 1,234,567.89
 *
 * MoneyUtils.convertToChinese(new BigDecimal("1234567.89"));
 * // 输出: 壹佰贰拾叁万肆仟伍佰陆拾柒元捌角玖分
 * }</pre>
 *
 * @author pangju666
 * @since 1.0.0
 */
public class MoneyUtils {
	/**
	 * 中文数字表示
	 *
	 * @since 1.0.0
	 */
	protected static final String[] CN_NUMBERS = {"零", "壹", "贰", "叁", "肆", "伍", "陆", "柒", "捌", "玖"};
	/**
	 * 千位内单位（拾、佰、仟）
	 *
	 * @since 1.0.0
	 */
	protected static final String[] CN_UNITS = {"", "拾", "佰", "仟"};
	/**
	 * 小数单位（角、分）
	 *
	 * @since 1.0.0
	 */
	protected static final String[] CN_DECIMAL_UNITS = {"角", "分"};
	/**
	 * 百（用于提取角、分）
	 *
	 * @deprecated 已经不再使用
	 * @since 1.0.0
	 */
	@Deprecated(forRemoval = true, since = "2.1.0")
	protected static final BigDecimal ONE_HUNDRED = new BigDecimal(100);
	/**
	 * 常量：整
	 *
	 * @since 1.0.0
	 */
	protected static final String ZHENG = "整";
	/**
	 * 常量：负
	 *
	 * @since 1.0.0
	 */
	protected static final String FU = "负";
	/**
	 * 常量：元
	 *
	 * @since 1.0.0
	 */
	protected static final String YUAN = "元";
	/**
	 * 线程安全的金额格式化器
	 *
	 * <p>{@code DecimalFormat} 不是线程安全的，因此这里使用 {@code ThreadLocal}</p>
	 *
	 * <p>symbols 取自 {@link Locale#ROOT}，舍入固定 {@link RoundingMode#HALF_UP}</p>
	 *
	 * @since 1.0.0
	 */
	protected static final ThreadLocal<DecimalFormat> DECIMAL_FORMAT = ThreadLocal.withInitial(() -> {
		DecimalFormat format = new DecimalFormat(
			"#,##0.00", DecimalFormatSymbols.getInstance(Locale.ROOT));
		format.setRoundingMode(RoundingMode.HALF_UP);
		return format;
	});
	/**
	 * 金额绝对值的上限（不含）。整数部分由 {@code long} 承载，达到
	 * {@code Long.MAX_VALUE + 1} 即溢出，{@code longValue()} 会静默截断成低位数字。
	 *
	 * @since 1.0.0
	 */
	protected static final BigDecimal MAX_ABSOLUTE_AMOUNT =
		new BigDecimal(Long.MAX_VALUE).add(BigDecimal.ONE);
	/**
	 * 大单位，从低到高每四位一节
	 *
	 * @since 1.0.0
	 */
	private static final String[] CN_BIG_UNITS = {"", "万", "亿", "万亿", "亿亿"};

	protected MoneyUtils() {
	}

	/**
	 * 将 {@link Double} 金额格式化为带千位分隔符的字符串。
	 * <p>格式：#,##0.00</p>
	 *
	 * <p>舍入模式固定为 {@link RoundingMode#HALF_UP}（四舍五入），{@code 0.005} 得到 {@code 0.01}，
	 * {@code 2.675} 得到 {@code 2.68}。</p>
	 *
	 * <p>千位与小数符号固定取自 {@link Locale#ROOT}，输出不随 JVM 默认区域设置变化。</p>
	 *
	 * @param amount 金额（可为 {@code null}）
	 * @return 格式化后的金额字符串，若输入为 {@code null} 返回空字符串
	 * @throws IllegalArgumentException 金额为 {@code NaN} 或无穷大
	 * @see #format(BigDecimal)
	 * @since 1.0.0
	 */
	public static String format(final Double amount) {
		if (Objects.isNull(amount)) {
			return StringUtils.EMPTY;
		}
		if (!Double.isFinite(amount)) {
			throw new IllegalArgumentException("金额不能为 NaN 或无穷大：" + amount);
		}
		return DECIMAL_FORMAT.get().format(BigDecimal.valueOf(amount));
	}

	/**
	 * 将 {@link BigDecimal} 金额格式化为带千位分隔符的字符串。
	 * <p>格式：#,##0.00</p>
	 *
	 * <p>舍入模式固定为 {@link RoundingMode#HALF_UP}（四舍五入），{@code 0.005} 得到 {@code 0.01}，
	 * {@code 2.675} 得到 {@code 2.68}。</p>
	 *
	 * <p>千位与小数符号固定取自 {@link Locale#ROOT}，输出不随 JVM 默认区域设置变化。</p>
	 *
	 * <p>示例：</p>
	 * <pre>{@code
	 * MoneyUtils.format(new BigDecimal("1234567.89"));
	 * // 输出：1,234,567.89
	 * }</pre>
	 *
	 * @param amount 金额（可为 {@code null}）
	 * @return 格式化后的金额字符串，若输入为 {@code null} 返回空字符串
	 * @since 1.0.0
	 */
	public static String format(final BigDecimal amount) {
		if (Objects.isNull(amount)) {
			return StringUtils.EMPTY;
		}
		return DECIMAL_FORMAT.get().format(amount);
	}

	/**
	 * 将 {@link Double} 金额转换为中文大写金额。
	 *
	 * @param amount 金额（可为 {@code null}）
	 * @return 中文大写金额字符串
	 * @throws IllegalArgumentException 金额为 {@code NaN} 或无穷大
	 * @throws IllegalArgumentException 金额绝对值四舍五入到分后达到 {@code Long.MAX_VALUE + 1}
	 * @see #convertToChinese(BigDecimal)
	 * @since 1.0.0
	 */
	public static String convertToChinese(final Double amount) {
		if (Objects.isNull(amount)) {
			return StringUtils.EMPTY;
		}
		if (!Double.isFinite(amount)) {
			throw new IllegalArgumentException("金额不能为 NaN 或无穷大：" + amount);
		}
		return convertToChinese(BigDecimal.valueOf(amount));
	}

	/**
	 * 将 {@link BigDecimal} 金额转换为中文大写金额。
	 * <p>支持：</p>
	 * <ul>
	 *     <li>负数（会加前缀“负”）</li>
	 *     <li>至多两位小数（角、分），多余位四舍五入</li>
	 *     <li>亿级及以上金额，最高到 {@code 9223372036854775807}</li>
	 * </ul>
	 *
	 * <p>规则：</p>
	 * <ul>
	 *     <li>整数部分每四位一节，节间以“万”“亿”“万亿”“亿亿”区分</li>
	 *     <li>小数部分按 {@code HALF_UP} 舍入到分，进位可穿透到整数部分：
	 *         {@code 1.999} 得“贰元整”，{@code 99999999.999} 得“壹亿元整”</li>
	 *     <li>“0角5分”形式将显示为“零伍分”</li>
	 *     <li>舍入后整数与小数部分均为零时统一输出“零元整”，{@code 0}、{@code 0.00}、
	 *         {@code -0.004} 结果相同</li>
	 * </ul>
	 *
	 * <p>示例：</p>
	 * <pre>
	 * 1234567.89 → 壹佰贰拾叁万肆仟伍佰陆拾柒元捌角玖分
	 * -100200300.05 → 负壹亿零贰拾万零叁佰元零伍分
	 * 10001 → 壹万零壹元整
	 * 0 → 零元整
	 * </pre>
	 *
	 * @param amount 金额（可为 {@code null}）
	 * @return 中文大写金额字符串
	 * @throws IllegalArgumentException 金额绝对值四舍五入到分后达到 {@code Long.MAX_VALUE + 1}，整数部分无法用 {@code long} 承载
	 * @since 1.0.0
	 */
	public static String convertToChinese(final BigDecimal amount) {
		if (Objects.isNull(amount)) {
			return StringUtils.EMPTY;
		}

		BigDecimal absAmount = amount.abs();
		if (absAmount.compareTo(MAX_ABSOLUTE_AMOUNT) >= 0) {
			throw new IllegalArgumentException(
				"金额绝对值超出可表示范围：必须小于 " + MAX_ABSOLUTE_AMOUNT.toPlainString());
		}

		BigDecimal normalized = absAmount.setScale(2, RoundingMode.HALF_UP);
		if (normalized.compareTo(MAX_ABSOLUTE_AMOUNT) >= 0) {   // 舍入后复核：0.999 会被进位推过上限
			throw new IllegalArgumentException(
				"金额四舍五入到分后超出可表示范围：必须小于 " + MAX_ABSOLUTE_AMOUNT.toPlainString());
		}

		if (normalized.signum() == 0) {
			return "零元整";
		}

		long integerPart = normalized.longValue();
		int decimalPart = normalized.subtract(new BigDecimal(integerPart))
			.movePointRight(2)
			.intValueExact();

		StringBuilder result = new StringBuilder();
		result.append(convertIntegerPartToChinese(integerPart)).append(YUAN);
		result.append(decimalPart == 0 ? ZHENG : convertDecimalPartToChinese(decimalPart));

		if (amount.signum() < 0) {
			result.insert(0, FU);
		}
		return result.toString();
	}

	/**
	 * 将整数部分转换为中文大写形式。
	 * <p>每四位为一节，从高位到低位拼接，节与节之间以“万”“亿”“万亿”“亿亿”区分。</p>
	 *
	 * <p>补“零”的条件有两条，缺一不可：</p>
	 * <ul>
	 *     <li>本节小于一千（自身高位为零），如 {@code 100200300} 的“零贰拾万”“零叁佰”</li>
	 *     <li>本节之前跳过了全零节，如 {@code 100001000} 的“零壹仟”</li>
	 * </ul>
	 *
	 * @param integerPart 整数部分，非负
	 * @return 中文大写整数部分字符串
	 * @throws IllegalArgumentException {@code integerPart} 为负
	 * @since 1.0.0
	 */
	protected static String convertIntegerPartToChinese(long integerPart) {
		if (integerPart < 0) {
			throw new IllegalArgumentException("整数部分不能为负：" + integerPart);
		}
		if (integerPart == 0) {
			return CN_NUMBERS[0];
		}

		int[] sections = new int[CN_BIG_UNITS.length];
		int count = 0;
		long rest = integerPart;
		while (rest > 0) {
			sections[count++] = (int) (rest % 10000);
			rest /= 10000;
		}

		StringBuilder result = new StringBuilder();
		boolean needZero = false;
		for (int index = count - 1; index >= 0; index--) {
			int section = sections[index];
			if (section == 0) {
				if (result.length() > 0) {
					needZero = true;
				}
				continue;
			}
			if (result.length() > 0 && (needZero || section < 1000)) {
				result.append(CN_NUMBERS[0]);
			}
			result.append(convertSectionToChinese(section)).append(CN_BIG_UNITS[index]);
			needZero = false;
		}
		return result.toString();
	}

	/**
	 * 将千位内（四位）数字转换为中文。
	 * <p>如：3050 → 叁仟零伍拾</p>
	 *
	 * @param section 四位节，0 到 9999
	 * @return 中文字符串，{@code 0} 返回空串
	 * @throws IllegalArgumentException {@code section} 不在 0 到 9999 之间
	 * @since 1.0.0
	 */
	protected static String convertSectionToChinese(int section) {
		if (section < 0 || section > 9999) {
			throw new IllegalArgumentException("四位节必须在 0 到 9999 之间：" + section);
		}

		StringBuilder sectionStr = new StringBuilder();
		int unitPos = 0;
		boolean zero = false;

		while (section > 0) {
			int digit = section % 10;
			if (digit == 0) {
				if (!zero && sectionStr.length() > 0) {
					sectionStr.insert(0, CN_NUMBERS[0]);
					zero = true;
				}
			} else {
				sectionStr.insert(0, CN_NUMBERS[digit] + CN_UNITS[unitPos]);
				zero = false;
			}
			unitPos++;
			section /= 10;
		}

		return sectionStr.toString();
	}

	/**
	 * 将小数部分（角、分）转换为中文大写。
	 * <p>示例：</p>
	 * <ul>
	 *     <li>10 → 壹角</li>
	 *     <li>5 → 零伍分</li>
	 *     <li>50 → 伍角</li>
	 * </ul>
	 *
	 * @param decimalPart 角分部分，取值 0 到 99（即元的小数部分乘以 100）
	 * @return 中文字符串，{@code 0} 返回空串
	 * @throws IllegalArgumentException {@code decimalPart} 不在 0 到 99 之间
	 * @since 1.0.0
	 */
	protected static String convertDecimalPartToChinese(int decimalPart) {
		if (decimalPart < 0 || decimalPart > 99) {
			throw new IllegalArgumentException("角分部分必须在 0 到 99 之间：" + decimalPart);
		}

		if (decimalPart == 0) {
			return StringUtils.EMPTY;
		}

		int jiao = decimalPart / 10;
		int fen = decimalPart % 10;

		StringBuilder result = new StringBuilder();
		if (jiao == 0 && fen > 0) {
			result.append("零");
		}
		if (jiao > 0) {
			result.append(CN_NUMBERS[jiao]).append(CN_DECIMAL_UNITS[0]);
		}
		if (fen > 0) {
			result.append(CN_NUMBERS[fen]).append(CN_DECIMAL_UNITS[1]);
		}
		return result.toString();
	}
}