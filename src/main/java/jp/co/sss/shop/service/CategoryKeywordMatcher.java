package jp.co.sss.shop.service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jp.co.sss.shop.entity.Category;
import jp.co.sss.shop.entity.CategoryKeyword;
import jp.co.sss.shop.repository.CategoryKeywordRepository;
import jp.co.sss.shop.util.Constant;

/**
 * イベント名・説明文から、登録済みキーワードに基づいて該当カテゴリを自動判定するサービス
 *
 * @author NOT_NULL
 */
@Service
public class CategoryKeywordMatcher {

	/**
	 * カテゴリキーワード　リポジトリ
	 */
	@Autowired
	CategoryKeywordRepository categoryKeywordRepository;

	/**
	 * イベント名・説明文に含まれるキーワードから、該当するカテゴリIDを判定する。
	 *
	 * <ul>
	 * <li>イベント名 または 説明文 に、キーワードが部分一致（大文字小文字は区別しない）していれば該当</li>
	 * <li>複数のキーワード・カテゴリにマッチした場合は、すべて返す</li>
	 * <li>削除済みカテゴリ、および空のキーワードは対象外</li>
	 * </ul>
	 *
	 * @param eventName イベント名
	 * @param description 説明文（null可）
	 * @return 該当カテゴリIDのリスト（重複なし、カテゴリID昇順）
	 */
	public List<Integer> detectCategoryIds(String eventName, String description) {

		// 判定対象テキスト（イベント名＋説明文）を小文字化して連結
		StringBuilder target = new StringBuilder();
		if (eventName != null) {
			target.append(eventName.toLowerCase());
		}
		target.append('\n');
		if (description != null) {
			target.append(description.toLowerCase());
		}
		String targetText = target.toString();

		Set<Integer> matchedCategoryIds = new LinkedHashSet<>();
		for (CategoryKeyword categoryKeyword : categoryKeywordRepository.findAll()) {
			Category category = categoryKeyword.getCategory();
			if (category == null || Constant.DELETED.equals(category.getDeleteFlag())) {
				// カテゴリが無い、または削除済みのキーワードは対象外
				continue;
			}

			String keyword = categoryKeyword.getKeyword();
			if (keyword == null || keyword.trim().isEmpty()) {
				continue;
			}

			if (targetText.contains(keyword.trim().toLowerCase())) {
				matchedCategoryIds.add(category.getId());
			}
		}

		// カテゴリID昇順に整列して返す
		List<Integer> result = new ArrayList<>(matchedCategoryIds);
		result.sort(Integer::compareTo);
		return result;
	}
}
