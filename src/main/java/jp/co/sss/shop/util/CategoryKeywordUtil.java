package jp.co.sss.shop.util;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * カテゴリキーワードの入力値整形用ユーティリティ
 *
 * @author NOT_NULL
 */
public class CategoryKeywordUtil {

	private CategoryKeywordUtil() {
	}

	/**
	 * 入力されたキーワードのリストを整形する。
	 * <ul>
	 * <li>前後の空白を除去</li>
	 * <li>空文字は除外</li>
	 * <li>重複は除外（入力順は保持）</li>
	 * </ul>
	 *
	 * @param keywords 入力されたキーワードのリスト（null可）
	 * @return 整形後のキーワードのリスト（重複・空なし）
	 */
	public static List<String> normalize(List<String> keywords) {
		Set<String> unique = new LinkedHashSet<>();
		if (keywords != null) {
			for (String keyword : keywords) {
				if (keyword != null && !keyword.trim().isEmpty()) {
					unique.add(keyword.trim());
				}
			}
		}
		return new ArrayList<>(unique);
	}
}
