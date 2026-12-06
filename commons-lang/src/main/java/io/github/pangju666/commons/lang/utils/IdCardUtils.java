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

import io.github.pangju666.commons.lang.pool.Constants;
import io.github.pangju666.commons.lang.pool.RegExPool;
import org.apache.commons.lang3.StringUtils;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * 身份证号码处理工具类
 * <p>包含身份证号码验证、性别解析、出生日期解析等功能</p>
 *
 * <p>{@link #validate(String)} 仅支持 18 位并可做完整校验；{@link #parseSex(String)} 与
 * {@link #parseBirthDate(String)} 支持 15/18 位，但不校验加权模 11 校验码，
 * 校验码错误的号码仍可能解析出性别或日期。</p>
 *
 * @author pangju666
 * @since 1.0.0
 */
public class IdCardUtils {
	/**
	 * {@link RegExPool#ID_CARD} 的预编译结果。
	 *
	 * @since 1.0.0
	 */
	protected static final Pattern PATTERN = RegExUtils.compile(RegExPool.ID_CARD, true, true);
	/**
	 * 18 位身份证的校验码表，下标为前 17 位加权和对 11 取模的结果。
	 *
	 * @since 1.0.0
	 */
	protected static final char[] VERIFY_CODE = {'1', '0', 'X', '9', '8', '7', '6', '5', '4', '3', '2'};
	/**
	 * 18 位身份证前 17 位数字生成校验码时的权重，与 {@link #VERIFY_CODE} 配合做模 11 校验。
	 *
	 * @since 1.0.0
	 */
	protected static final int[] VERIFY_CODE_WEIGHT = {7, 9, 10, 5, 8, 4, 2, 1, 6, 3, 7, 9, 10, 5, 8, 4, 2};
	/**
	 * 出生年份下限。更早的年份在实名登记中不存在
	 *
	 * @since 1.0.0
	 */
	protected static final int MIN_YEAR = 1920;

	/**
	 * 15 位：全数字
	 *
	 * @since 2.1.0
	 */
	private static final Pattern ID_CARD_15 = Pattern.compile("^\\d{15}$");
	/**
	 * 18 位：前 17 位数字，末位数字或 X
	 *
	 * @since 2.1.0
	 */
	private static final Pattern ID_CARD_18 = Pattern.compile("^\\d{17}[\\dXx]$");

	protected IdCardUtils() {
	}

	/**
	 * 验证身份证号码有效性
	 *
	 * <p>依次校验非空、长度、格式、加权模 11 校验码、出生日期，全部通过才返回 {@code true}。</p>
	 *
	 * <p>格式由 {@link RegExPool#ID_CARD} 完成，其中已含出生日期真实性与年份 {@code 1900–2099}
	 * 的限制；本方法另外要求年份不早于 {@link #MIN_YEAR}、日期不晚于今天。末位 {@code x}
	 * 与 {@code X} 等价。</p>
	 *
	 * @param idCardNumber 待验证的身份证号码（只支持18位身份证，必须是非空字符串）
	 * @return true-有效身份证号码，false-无效身份证号码
	 * @since 1.0.0
	 */
	public static boolean validate(final String idCardNumber) {
		if (StringUtils.isBlank(idCardNumber)) {
			return false;
		}
		if (idCardNumber.length() != 18) {
			return false;
		}
		if (!RegExUtils.matches(PATTERN, idCardNumber)) {
			return false;
		}

		int count = 0;
		for (int i = 0; i < 17; i++) {
			int index = idCardNumber.charAt(i) - Constants.START_NUMBER_CHARACTER;
			count += index * VERIFY_CODE_WEIGHT[i];
		}
		char verifyCode = VERIFY_CODE[count % 11];
		if (Character.toUpperCase(idCardNumber.charAt(17)) != verifyCode) {
			return false;
		}

		LocalDate birthDate = parseBirthDate(idCardNumber);
		if (Objects.isNull(birthDate) || birthDate.getYear() < MIN_YEAR) {
			return false;
		}
		return !birthDate.isAfter(LocalDate.now());
	}

	/**
	 * 解析身份证持有者性别
	 *
	 * @param idCardNumber 身份证号码（15 位或 18 位）
	 * @return “男”-性别位为奇数，“女”-为偶数，{@code null}-非 15/18 位或含非法字符；
	 * 性别位在 18 位号码中为第 17 位、15 位号码中为第 15 位（即末位）；
	 * 本方法不校验校验码与出生日期，校验码错误的号码仍可能返回性别
	 * @since 1.0.0
	 */
	public static String parseSex(final String idCardNumber) {
		if (StringUtils.isBlank(idCardNumber)) {
			return null;
		}
		if (ID_CARD_15.matcher(idCardNumber).matches()) {
			return (idCardNumber.charAt(14) - '0') % 2 == 0 ? "女" : "男";
		}
		if (ID_CARD_18.matcher(idCardNumber).matches()) {
			return (idCardNumber.charAt(16) - '0') % 2 == 0 ? "女" : "男";
		}
		return null;
	}

	/**
	 * 解析身份证出生日期。
	 *
	 * <p>只校验位数与字符形状，以及年月日组合是否真实存在（如 2 月 30 日返回 {@code null}）。
	 * 不校验加权模 11 校验码，也不限制年份上下限，因此 {@code 111111111111111111}
	 * 会返回 {@code 1111-11-11}——该号码校验码位不符，{@link #validate(String)} 返回
	 * {@code false}。需要严格判定时请先调用 {@link #validate(String)}。</p>
	 *
	 * <p>15 位号码的年份固定按 {@code 19xx} 补全，因此只可能落在 1900–1999；
	 * 18 位号码的年份按原样解析，{@code 0000} 也是合法的 {@link LocalDate}。</p>
	 *
	 * @param idCardNumber 身份证号码（15 位或 18 位）
	 * @return 出生日期；{@code null} 表示位数或字符不合法，或月日组合不存在
	 * @see #validate(String)
	 * @since 1.0.0
	 */
	public static LocalDate parseBirthDate(final String idCardNumber) {
		if (StringUtils.isBlank(idCardNumber)) {
			return null;
		}

		final boolean is15 = ID_CARD_15.matcher(idCardNumber).matches();
		if (!is15 && !ID_CARD_18.matcher(idCardNumber).matches()) {
			return null;
		}

		final int yearLength = is15 ? 2 : 4;
		final int monthStart = 6 + yearLength;
		final int yearOffset = is15 ? 1900 : 0;
		try {
			final int year = Integer.parseInt(idCardNumber.substring(6, monthStart)) + yearOffset;
			final int month = Integer.parseInt(idCardNumber.substring(monthStart, monthStart + 2));
			final int day = Integer.parseInt(idCardNumber.substring(monthStart + 2, monthStart + 4));
			return LocalDate.of(year, month, day);
		} catch (DateTimeException | NumberFormatException ignored) {
			return null;
		}
	}
}
