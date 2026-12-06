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
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.CalendarUtils;

import java.text.ParseException;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.Period;
import java.time.temporal.ChronoUnit;
import java.time.temporal.Temporal;
import java.util.Calendar;
import java.util.Date;
import java.util.Objects;
import java.util.Optional;

/**
 * 日期时间工具类，提供日期解析、转换、计算等功能，继承了{@link org.apache.commons.lang3.time.DateUtils}的功能
 *
 * @author pangju666
 * @see org.apache.commons.lang3.time.DateUtils
 * @since 1.0.0
 */
public class DateUtils extends org.apache.commons.lang3.time.DateUtils {
	protected DateUtils() {
	}

	/**
	 * 将字符串解析为Date对象，使用预设格式{@link Constants#DATE_FORMAT}、{@link Constants#DATETIME_FORMAT}, "yyyy-MM-dd HH:mm"
	 *
	 * @param str 要解析的日期字符串
	 * @return 解析成功的Date对象，解析失败或空输入时返回null
	 * @since 1.0.0
	 */
	public static Date parseDate(final String str) {
		return parseDateOrDefault(str, null);
	}

	/**
	 * 将字符串解析为Date对象，使用预设格式{@link Constants#DATE_FORMAT}、{@link Constants#DATETIME_FORMAT}, "yyyy-MM-dd HH:mm"
	 *
	 * @param str         要解析的日期字符串
	 * @param defaultDate 默认返回值（当解析失败或空输入时使用）
	 * @return 解析成功的Date对象，失败返回defaultDate
	 * @since 1.0.0
	 */
	public static Date parseDateOrDefault(final String str, final Date defaultDate) {
		try {
			if (StringUtils.isBlank(str)) {
				return defaultDate;
			}
			return parseDate(str, Constants.DATE_FORMAT, Constants.DATETIME_FORMAT, "yyyy-MM-dd HH:mm");
		} catch (ParseException e) {
			return defaultDate;
		}
	}

	/**
	 * 将字符串解析为Date对象，使用自定义格式
	 *
	 * @param str           要解析的日期字符串
	 * @param defaultDate   默认返回值（当解析失败或空输入时使用）
	 * @param parsePatterns 自定义日期格式模式数组
	 * @return 解析成功的Date对象，失败返回defaultDate
	 * @since 1.0.0
	 */
	public static Date parseDateOrDefault(final String str, final Date defaultDate, final String... parsePatterns) {
		try {
			if (StringUtils.isBlank(str)) {
				return defaultDate;
			}
			return parseDate(str, parsePatterns);
		} catch (ParseException e) {
			return defaultDate;
		}
	}

	/**
	 * 获取当前时间的Date对象
	 *
	 * @return 当前系统时间的Date实例
	 * @since 1.0.0
	 */
	public static Date nowDate() {
		return new Date();
	}

	/**
	 * 将时间戳转换为Date对象
	 *
	 * @param timestamp 时间戳
	 * @return 对应的Date对象，输入为null时返回null
	 * @since 1.0.0
	 */
	public static Date toDate(final Long timestamp) {
		return toDate(timestamp, null);
	}

	/**
	 * 将时间戳转换为Date对象，支持默认值
	 *
	 * @param timestamp    时间戳
	 * @param defaultValue 默认返回值
	 * @return 对应的Date对象，输入为null时返回defaultValue
	 * @since 1.0.0
	 */
	public static Date toDate(final Long timestamp, final Date defaultValue) {
		if (Objects.isNull(timestamp)) {
			return defaultValue;
		}
		return new Date(timestamp);
	}

	/**
	 * 将 {@link Instant} 转换为 {@link Date}。
	 * <p>
	 * 当 {@code instant} 为 {@code null} 时返回 {@code null}。
	 * 等价于调用 {@link #toDate(Instant, Date) toDate(instant, null)}。
	 * 转换基于时间戳，不涉及时区换算。
	 * </p>
	 *
	 * @param instant 待转换的时间点
	 * @return 转换得到的 {@link Date}；当 {@code instant} 为 {@code null} 时返回 {@code null}
	 * @since 1.0.0
	 */
	public static Date toDate(final Instant instant) {
		return toDate(instant, null);
	}

	/**
	 * 将 {@link Instant} 转换为 {@link Date}，支持空值默认返回。
	 * <p>
	 * 当 {@code instant} 为 {@code null} 时返回 {@code defaultValue}；
	 * 否则返回 {@link Date#from(Instant)}。转换基于时间戳，不涉及时区换算。
	 * </p>
	 *
	 * @param instant      待转换的时间点
	 * @param defaultValue 当 {@code instant} 为 {@code null} 时返回的默认值
	 * @return 转换得到的 {@link Date} 或 {@code defaultValue}
	 * @since 1.0.0
	 */
	public static Date toDate(final Instant instant, final Date defaultValue) {
		if (Objects.isNull(instant)) {
			return defaultValue;
		}
		return Date.from(instant);
	}

	/**
	 * 获取Date对象的时间戳
	 *
	 * @param date 日期对象
	 * @return 毫秒级时间戳，输入为null时返回null
	 * @since 1.0.0
	 */
	public static Long getTime(final Date date) {
		return getTime(date, null);
	}

	/**
	 * 获取Date对象的时间戳，支持默认值
	 *
	 * @param date         日期对象
	 * @param defaultValue 默认返回值
	 * @return 毫秒级时间戳，输入为null时返回defaultValue
	 * @since 1.0.0
	 */
	public static Long getTime(final Date date, final Long defaultValue) {
		if (Objects.isNull(date)) {
			return defaultValue;
		}
		return date.getTime();
	}

	/**
	 * 将 {@link Date} 转换为 {@link Instant}。
	 * <p>
	 * 当 {@code date} 为 {@code null} 时返回 {@code null}。等价于
	 * {@link #toInstant(Date, Instant) toInstant(date, null)}。
	 * 该转换基于时间戳，不涉及时区换算。
	 * </p>
	 *
	 * @param date 待转换的日期
	 * @return 转换得到的 {@link Instant}；当 {@code date} 为 {@code null} 时返回 {@code null}
	 * @since 1.0.0
	 */
	public static Instant toInstant(final Date date) {
		return toInstant(date, null);
	}

	/**
	 * 将 {@link Date} 转换为 {@link Instant}，支持空值默认返回。
	 * <p>
	 * 当 {@code date} 为 {@code null} 时返回 {@code defaultValue}；
	 * 否则返回 {@link Date#toInstant()}。该转换基于时间戳，不涉及时区换算。
	 * </p>
	 *
	 * @param date         待转换的日期
	 * @param defaultValue 当 {@code date} 为 {@code null} 时返回的默认值
	 * @return 转换得到的 {@link Instant} 或 {@code defaultValue}
	 * @since 1.0.0
	 */
	public static Instant toInstant(final Date date, final Instant defaultValue) {
		if (Objects.isNull(date)) {
			return defaultValue;
		}
		return date.toInstant();
	}

	/**
	 * 计算两个时间点之间的毫秒差（绝对值）。
	 *
	 * <p>等价于 {@code durationBetween(date1, date2).toMillis()}，与参数顺序无关。
	 *
	 * @param date1 第一个日期
	 * @param date2 第二个日期
	 * @return 毫秒数（非负）；任一参数为 {@code null} 时返回 {@code null}
	 * @see #durationBetween
	 * @since 1.0.0
	 */
	public static Long betweenMillis(final Date date1, final Date date2) {
		return Optional.ofNullable(durationBetween(date1, date2)).map(Duration::toMillis).orElse(null);
	}

	/**
	 * 计算两个时间点之间的秒数差（绝对值）。
	 *
	 * <p>等价于 {@code durationBetween(date1, date2).toSeconds()}，与参数顺序无关。
	 *
	 * @param date1 第一个日期
	 * @param date2 第二个日期
	 * @return 秒数（非负）；任一参数为 {@code null} 时返回 {@code null}
	 * @see #durationBetween
	 * @since 1.0.0
	 */
	public static Long betweenSeconds(final Date date1, final Date date2) {
		return Optional.ofNullable(durationBetween(date1, date2)).map(Duration::toSeconds).orElse(null);
	}

	/**
	 * 计算两个时间点之间的分钟差（绝对值）。
	 *
	 * <p>等价于 {@code durationBetween(date1, date2).toMinutes()}，与参数顺序无关。
	 *
	 * @param date1 第一个日期
	 * @param date2 第二个日期
	 * @return 分钟数（非负）；任一参数为 {@code null} 时返回 {@code null}
	 * @see #durationBetween
	 * @since 1.0.0
	 */
	public static Long betweenMinutes(final Date date1, final Date date2) {
		return Optional.ofNullable(durationBetween(date1, date2)).map(Duration::toMinutes).orElse(null);
	}

	/**
	 * 计算两个时间点之间的小时差（绝对值）。
	 *
	 * <p>等价于 {@code durationBetween(date1, date2).toHours()}，与参数顺序无关。
	 *
	 * @param date1 第一个日期
	 * @param date2 第二个日期
	 * @return 小时数（非负）；任一参数为 {@code null} 时返回 {@code null}
	 * @see #durationBetween
	 * @since 1.0.0
	 */
	public static Long betweenHours(final Date date1, final Date date2) {
		return Optional.ofNullable(durationBetween(date1, date2)).map(Duration::toHours).orElse(null);
	}

	/**
	 * 计算两个日期之间的日历天数（绝对值，忽略时分秒）。
	 *
	 * <p>按本地日期计算，不是实耗时间：同一天 23:59 与次日 00:01 返回 {@code 1}；
	 * 跨夏令时的一天可能只有 23 或 25 小时，因此
	 * {@code betweenDays(a, b) * 24} 不一定等于 {@link #betweenHours}。
	 *
	 * <p>需要实耗时长请用 {@link #durationBetween}。
	 *
	 * <p>需要“几年几个月几天”的字段组合请用 {@link #periodBetween}。
	 *
	 * @param date1 第一个日期，可为 {@code null}
	 * @param date2 第二个日期，可为 {@code null}
	 * @return 日历天数（非负）；任一参数为 {@code null} 时返回 {@code null}
	 * @see ChronoUnit#between(Temporal, Temporal)
	 * @since 1.0.0
	 */
	public static Long betweenDays(final Date date1, final Date date2) {
		if (ObjectUtils.anyNull(date1, date2)) {
			return null;
		}

		LocalDate localDate1 = CalendarUtils.toLocalDateTime(toCalendar(date1)).toLocalDate();
		LocalDate localDate2 = CalendarUtils.toLocalDateTime(toCalendar(date2)).toLocalDate();
		return Math.abs(ChronoUnit.DAYS.between(localDate1, localDate2));
	}

	/**
	 * 计算两个日期之间的完整年数（绝对值，忽略时分秒）。
	 *
	 * <p>按日历口径统计跨过的整年，与参数顺序无关。不足一年的部分直接丢弃，
	 * 闰日附近的结果可能小于直觉：2 月 29 日到次年 2 月 28 日返回 {@code 0}，
	 * 到次年 3 月 1 日才返回 {@code 1}。
	 *
	 * <p>需要“几年几个月几天”的字段组合请用 {@link #periodBetween}。
	 *
	 * @param date1 第一个日期，可为 {@code null}
	 * @param date2 第二个日期，可为 {@code null}
	 * @return 完整年数（非负）；任一参数为 {@code null} 时返回 {@code null}
	 * @see ChronoUnit#between(Temporal, Temporal)
	 * @since 1.1.0
	 */
	public static Long betweenYears(final Date date1, final Date date2) {
		if (ObjectUtils.anyNull(date1, date2)) {
			return null;
		}

		LocalDate localDate1 = CalendarUtils.toLocalDateTime(toCalendar(date1)).toLocalDate();
		LocalDate localDate2 = CalendarUtils.toLocalDateTime(toCalendar(date2)).toLocalDate();
		return Math.abs(ChronoUnit.YEARS.between(localDate1, localDate2));
	}

	/**
	 * 计算两个日期之间的完整月数（绝对值，忽略时分秒）。
	 *
	 * <p>按日历口径统计跨过的整月，月末日期可能小于直觉：
	 * 1 月 31 日到 2 月 29 日返回 {@code 0}，2 月 29 日到次年 2 月 28 日返回 {@code 11}。
	 *
	 * <p>需要“几年几个月几天”的字段组合请用 {@link #periodBetween}。
	 *
	 * @param date1 第一个日期
	 * @param date2 第二个日期
	 * @return 完整月数（非负）；任一参数为 {@code null} 时返回 {@code null}
	 * @see ChronoUnit#between(Temporal, Temporal)
	 * @since 1.1.0
	 */
	public static Long betweenMonths(final Date date1, final Date date2) {
		if (ObjectUtils.anyNull(date1, date2)) {
			return null;
		}

		LocalDate localDate1 = CalendarUtils.toLocalDateTime(toCalendar(date1)).toLocalDate();
		LocalDate localDate2 = CalendarUtils.toLocalDateTime(toCalendar(date2)).toLocalDate();
		return Math.abs(ChronoUnit.MONTHS.between(localDate1, localDate2));
	}

	/**
	 * 计算两个日期之间的Duration对象
	 *
	 * @param date1 第一个日期
	 * @param date2 第二个日期
	 * @return Duration对象，任一输入为null时返回null
	 * @deprecated 请使用 {@link #durationBetween} 代替
	 * @since 1.0.0
	 */
	@Deprecated(forRemoval = true, since = "2.1.0")
	protected static Duration between(final Date date1, final Date date2) {
		return durationBetween(date1, date2);
	}

	/**
	 * 计算两个时间点之间的时长（绝对值，精确到毫秒）。
	 *
	 * @param date1 第一个时间点，可为 {@code null}
	 * @param date2 第二个时间点，可为 {@code null}
	 * @return 时长（非负）；任一参数为 {@code null} 时返回 {@code null}
	 * @since 1.1.0
	 */
	public static Duration durationBetween(final Date date1, final Date date2) {
		if (ObjectUtils.anyNull(date1, date2)) {
			return null;
		}

		return Duration.ofMillis(Math.abs(date1.getTime() - date2.getTime()));
	}

	/**
	 * 计算两个日期之间的年月日差（绝对值，忽略时分秒）。
	 *
	 * <p>返回值是“几年几个月几天”的字段组合，不能直接换算成天数；
	 * 需要精确天数请用 {@link #betweenDays}。
	 *
	 * @param date1 第一个日期，可为 {@code null}
	 * @param date2 第二个日期，可为 {@code null}
	 * @return 年月日差（非负）；任一参数为 {@code null} 时返回 {@code null}
	 * @since 1.1.0
	 */
	public static Period periodBetween(final Date date1, final Date date2) {
		if (ObjectUtils.anyNull(date1, date2)) {
			return null;
		}

		LocalDate localDate1 = CalendarUtils.toLocalDateTime(toCalendar(date1)).toLocalDate();
		LocalDate localDate2 = CalendarUtils.toLocalDateTime(toCalendar(date2)).toLocalDate();

		if (localDate1.isAfter(localDate2)) {
			return Period.between(localDate2, localDate1);
		} else {
			return Period.between(localDate1, localDate2);
		}
	}

	/**
	 * 计算两个日期在 {@link Calendar#YEAR} 字段上的数值差（绝对值）。
	 *
	 * <p>即“年份数字之差”，不是“满多少年”：2020-12-31 与 2021-01-01 返回 {@code 1}。
	 * 需要完整年数请用 {@link #betweenYears}。
	 *
	 * @param date1 第一个日期，可为 {@code null}
	 * @param date2 第二个日期，可为 {@code null}
	 * @return 年份取值的绝对差；任一参数为 {@code null} 时返回 {@code null}
	 * @see #truncateBetween
	 * @since 1.0.0
	 */
	public static Integer truncateBetweenYears(final Date date1, final Date date2) {
		return truncateBetween(date1, date2, Calendar.YEAR);
	}

	/**
	 * 计算两个日期在 {@link Calendar#MONTH} 字段上的数值差（绝对值）。
	 *
	 * <p>只看月份、不看年份，且 {@link Calendar#MONTH} 从 {@code 0} 开始：
	 * 2024-01-15 与 2024-03-20 返回 {@code 2}；
	 * 2023-12-01 与 2024-01-01 返回 {@code 11}。
	 * 需要完整月数请用 {@link #betweenMonths}。
	 *
	 * @param date1 第一个日期，可为 {@code null}
	 * @param date2 第二个日期，可为 {@code null}
	 * @return 月份取值的绝对差；任一参数为 {@code null} 时返回 {@code null}
	 * @see #truncateBetween
	 * @since 1.0.0
	 */
	public static Integer truncateBetweenMonths(final Date date1, final Date date2) {
		return truncateBetween(date1, date2, Calendar.MONTH);
	}

	/**
	 * 计算两个日期在 {@link Calendar#DATE} 字段（月内第几天）上的数值差（绝对值）。
	 *
	 * <p>只看日号，不看年月：2024-01-31 与 2024-02-01 返回 {@code 30}。
	 * 需要实际天数请用 {@link #betweenDays}。
	 *
	 * @param date1 第一个日期，可为 {@code null}
	 * @param date2 第二个日期，可为 {@code null}
	 * @return 日号取值的绝对差；任一参数为 {@code null} 时返回 {@code null}
	 * @see #truncateBetween
	 * @since 1.0.0
	 */
	public static Integer truncateBetweenDays(final Date date1, final Date date2) {
		return truncateBetween(date1, date2, Calendar.DATE);
	}

	/**
	 * 计算两个时间点在 {@link Calendar#HOUR} 字段上的数值差（绝对值）。
	 *
	 * <p>只看小时、不看日期，且 {@link Calendar#HOUR} 为 12 小时制（0–11）：
	 * 10:00 与 14:00 的取值为 10 和 2，返回 {@code 8}。
	 * 需要实耗小时请用 {@link #betweenHours}。
	 *
	 * @param date1 第一个日期，可为 {@code null}
	 * @param date2 第二个日期，可为 {@code null}
	 * @return 小时取值的绝对差；任一参数为 {@code null} 时返回 {@code null}
	 * @see #truncateBetween
	 * @since 1.0.0
	 */
	public static Integer truncateBetweenHours(final Date date1, final Date date2) {
		return truncateBetween(date1, date2, Calendar.HOUR);
	}

	/**
	 * 计算两个时间点在 {@link Calendar#MINUTE} 字段上的数值差（绝对值）。
	 *
	 * <p>只看分钟、不看小时，字段取值 0–59：
	 * 10:50 与 11:10 的取值为 50 和 10，返回 {@code 40}，而两者实际相差 20 分钟。
	 * 需要实耗分钟请用 {@link #betweenMinutes}。
	 *
	 * @param date1 第一个日期，可为 {@code null}
	 * @param date2 第二个日期，可为 {@code null}
	 * @return 分钟取值的绝对差；任一参数为 {@code null} 时返回 {@code null}
	 * @see #truncateBetween
	 * @since 1.0.0
	 */
	public static Integer truncateBetweenMinutes(final Date date1, final Date date2) {
		return truncateBetween(date1, date2, Calendar.MINUTE);
	}

	/**
	 * 计算两个时间点在 {@link Calendar#SECOND} 字段上的数值差（绝对值）。
	 *
	 * <p>只看秒、不看分钟，字段取值 0–59：
	 * 10:00:50 与 10:01:10 的取值为 50 和 10，返回 {@code 40}，而两者实际相差 20 秒。
	 * 需要实耗秒数请用 {@link #betweenSeconds}。
	 *
	 * @param date1 第一个日期，可为 {@code null}
	 * @param date2 第二个日期，可为 {@code null}
	 * @return 秒取值的绝对差；任一参数为 {@code null} 时返回 {@code null}
	 * @see #truncateBetween
	 * @since 1.0.0
	 */
	public static Integer truncateBetweenSeconds(final Date date1, final Date date2) {
		return truncateBetween(date1, date2, Calendar.SECOND);
	}

	/**
	 * 计算两个日期在指定 {@link Calendar} 字段上的数值差（绝对值）。
	 *
	 * <p><b>语义是“两端在该字段上的取值相减”，不是“两者经过的时间”：</b>
	 * 例如 2024-01-31 与 2024-02-01 在 {@link Calendar#DATE} 上的取值分别是 31 和 1，
	 * 返回 {@code 30}，而两者实际只相差 1 天。
	 *
	 * <p>字段本身另带约定：{@link Calendar#MONTH} 从 {@code 0} 开始，
	 * {@link Calendar#HOUR} 为 12 小时制（0–11），需要 24 小时制请传
	 * {@link Calendar#HOUR_OF_DAY}。
	 *
	 * @param date1 第一个日期，可为 {@code null}
	 * @param date2 第二个日期，可为 {@code null}
	 * @param field 参与比较的字段，取值见 {@link Calendar} 常量
	 * @return 字段取值的绝对差；任一参数为 {@code null} 时返回 {@code null}
	 * @since 1.0.0
	 */
	public static Integer truncateBetween(final Date date1, final Date date2, final int field) {
		if (ObjectUtils.anyNull(date1, date2)) {
			return null;
		}

		int amount1 = toCalendar(date1).get(field);
		int amount2 = toCalendar(date2).get(field);
		return Math.abs(amount1 - amount2);
	}

	/**
	 * 计算年龄（周岁）。
	 *
	 * <p>按 JVM 默认时区的自然日比较，忽略时分秒，返回已满的整年数。
	 * 例如 2000-02-29 出生：2026-02-28 返回 25，2026-03-01 返回 26。
	 *
	 * @param birthDate 出生日期，其自然日不得晚于今天
	 * @return 周岁（非负）；{@code birthDate} 为 {@code null} 时返回 {@code null}
	 * @throws IllegalArgumentException 出生日期的自然日晚于今天
	 * @see Period#getYears()
	 * @since 1.0.0
	 */
	public static Integer calculateAge(final Date birthDate) {
		if (Objects.isNull(birthDate)) {
			return null;
		}

		LocalDate today = CalendarUtils.toLocalDateTime(toCalendar(nowDate())).toLocalDate();
		LocalDate birth = CalendarUtils.toLocalDateTime(toCalendar(birthDate)).toLocalDate();
		if (birth.isAfter(today)) {
			throw new IllegalArgumentException("出生日期不得晚于今天");
		}
		return Period.between(birth, today).getYears();
	}
}