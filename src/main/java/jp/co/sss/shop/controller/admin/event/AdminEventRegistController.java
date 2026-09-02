package jp.co.sss.shop.controller.admin.event;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import jp.co.sss.shop.entity.Category;
import jp.co.sss.shop.entity.Event;
import jp.co.sss.shop.entity.EventCategory;
import jp.co.sss.shop.form.EventForm;
import jp.co.sss.shop.repository.CategoryRepository;
import jp.co.sss.shop.repository.EventCategoryRepository;
import jp.co.sss.shop.repository.EventRepository;
import jp.co.sss.shop.service.BeanTools;
import jp.co.sss.shop.service.CategoryKeywordMatcher;
import jp.co.sss.shop.util.Constant;

/**
 * イベント管理 登録機能のコントローラクラス
 *
 * @author NOT_NULL
 */
@Controller
public class AdminEventRegistController {

	/**
	 * カテゴリ情報　リポジトリ
	 */
	@Autowired
	CategoryRepository categoryRepository;

	/**
	 * イベント情報　リポジトリ
	 */
	@Autowired
	EventRepository eventRepository;

	/**
	 * イベントカテゴリ紐づけ　リポジトリ
	 */
	@Autowired
	EventCategoryRepository eventCategoryRepository;

	/**
	 * セッション
	 */
	@Autowired
	HttpSession session;

	/**
	 * Entity、Form、Bean間のデータコピーサービス
	 */
	@Autowired
	BeanTools beanTools;

	/**
	 * イベント名・説明文からのカテゴリ自動判定サービス
	 */
	@Autowired
	CategoryKeywordMatcher categoryKeywordMatcher;

	/**
	 * 入力画面　表示処理(POST)
	 *
	 * @return "redirect:/admin/event/regist/input" 入力画面　表示処理
	 */
	@RequestMapping(path = "/admin/event/regist/input", method = RequestMethod.POST)
	public String registInput() {

		// セッションスコープより入力情報を取り出す
		EventForm eventForm = (EventForm) session.getAttribute("eventForm");

		if (eventForm == null) {
			// 空の入力フォーム情報をセッションに保持 登録ボタンからの遷移
			session.setAttribute("eventForm", new EventForm());
		}

		return "redirect:/admin/event/regist/input";
	}

	/**
	 * 入力画面　表示処理(GET)
	 *
	 * @param model Viewとの値受渡し
	 * @return "admin/event/regist_input" 入力画面　表示
	 */
	@RequestMapping(path = "/admin/event/regist/input", method = RequestMethod.GET)
	public String registInput(Model model) {

		// セッションから入力フォーム情報取得
		EventForm eventForm = (EventForm) session.getAttribute("eventForm");
		if (eventForm == null) {
			// セッション情報がない場合、エラー
			return "redirect:/syserror";
		}

		// セッションから入力チェックエラー情報取得
		BindingResult result = (BindingResult) session.getAttribute("result");
		if (result != null) {
			// セッションにエラー情報がある場合、エラー情報をリクエストスコープに設定
			model.addAttribute("org.springframework.validation.BindingResult.eventForm", result);
			// セッションからエラー情報を削除
			session.removeAttribute("result");
		}

		// 入力フォーム情報をスコープに設定
		model.addAttribute("eventForm", eventForm);

		return "admin/event/regist_input";
	}

	/**
	 * 登録入力確認処理
	 *
	 * @param form 入力フォーム
	 * @param result 入力値チェックの結果
	 * @return
	 *   入力値エラーあり："redirect:/admin/event/regist/input" 入力画面　表示処理
	 *   入力値エラーなし："redirect:/admin/event/regist/check" 登録確認画面　表示処理
	 */
	@RequestMapping(path = "/admin/event/regist/check", method = RequestMethod.POST)
	public String registInputCheck(@Valid @ModelAttribute EventForm form, BindingResult result) {

		// 直前のセッション情報を取得
		EventForm lastEventForm = (EventForm) session.getAttribute("eventForm");
		if (lastEventForm == null) {
			// セッション情報が無い場合、エラー
			return "redirect:/syserror";
		}

		// 開催終了日が開催開始日より前の場合はエラー
		if (form.getStartDate() != null && form.getEndDate() != null
				&& form.getEndDate().isBefore(form.getStartDate())) {
			result.rejectValue("endDate", "eventForm.date.order.message", "終了日は開始日以降の日付を入力してください。");
		}

		// 手動で選択されたカテゴリID(null安全に整形)
		List<Integer> manualIds = new ArrayList<>();
		if (form.getCategoryIds() != null) {
			manualIds.addAll(form.getCategoryIds());
		}

		// イベント名・説明文から、カテゴリを自動判定する
		// (手動で選択済みのカテゴリは、確認画面での重複表示を避けるため除外する)
		List<Integer> autoIds = categoryKeywordMatcher.detectCategoryIds(form.getName(), form.getDescription());
		autoIds.removeAll(manualIds);

		// 手動選択・自動判定それぞれのカテゴリ名を確認画面用にセット
		form.setCategoryNames(resolveCategoryNames(manualIds));
		form.setAutoCategoryIds(autoIds);
		form.setAutoCategoryNames(resolveCategoryNames(autoIds));

		// 手動・自動あわせて1件もカテゴリが紐付かない場合はエラー
		if (manualIds.isEmpty() && autoIds.isEmpty()) {
			result.rejectValue("categoryIds", "eventForm.category.requiredOrAuto.message",
					"カテゴリを1つ以上選択するか、イベント名・説明文に登録済みキーワードを含めてください。");
		}

		// 入力フォームをセッションに保持
		session.setAttribute("eventForm", form);

		if (result.hasErrors()) {
			// 入力値にエラーがあった場合、エラー情報をセッションに保持
			session.setAttribute("result", result);
			return "redirect:/admin/event/regist/input";
		}

		return "redirect:/admin/event/regist/check";
	}

	/**
	 * 登録確認画面　表示処理
	 *
	 * @param model Viewとの値受渡し
	 * @return "admin/event/regist_check" 登録確認画面表示
	 */
	@RequestMapping(path = "/admin/event/regist/check", method = RequestMethod.GET)
	public String registCheck(Model model) {

		// セッションから入力フォーム情報取得
		EventForm eventForm = (EventForm) session.getAttribute("eventForm");
		if (eventForm == null) {
			// セッション情報がない場合、エラー
			return "redirect:/syserror";
		}

		model.addAttribute("eventForm", eventForm);

		return "admin/event/regist_check";
	}

	/**
	 * 情報登録処理
	 *
	 * @return "redirect:/admin/event/regist/complete" 登録完了画面　表示処理
	 */
	@Transactional
	@RequestMapping(path = "/admin/event/regist/complete", method = RequestMethod.POST)
	public String registComplete() {

		EventForm eventForm = (EventForm) session.getAttribute("eventForm");
		if (eventForm == null) {
			return "redirect:/syserror";
		}

		// イベント情報を保存(IDを確定させる)
		Event event = beanTools.copyEventFormToEntity(eventForm);
		event.setDeleteFlag(Constant.NOT_DELETED);
		eventRepository.save(event);

		// 手動で選択されたカテゴリと、自動判定されたカテゴリを、あわせて中間テーブルに登録する
		// (重複は除去。確認画面で提示した内容と一致させる)
		Set<Integer> targetCategoryIds = new LinkedHashSet<>();
		if (eventForm.getCategoryIds() != null) {
			targetCategoryIds.addAll(eventForm.getCategoryIds());
		}
		if (eventForm.getAutoCategoryIds() != null) {
			targetCategoryIds.addAll(eventForm.getAutoCategoryIds());
		}

		for (Integer categoryId : targetCategoryIds) {
			Category category = categoryRepository.findById(categoryId).orElse(null);
			if (category != null) {
				EventCategory eventCategory = new EventCategory();
				eventCategory.setEvent(event);
				eventCategory.setCategory(category);
				eventCategoryRepository.save(eventCategory);
			}
		}

		session.removeAttribute("eventForm");

		return "redirect:/admin/event/regist/complete";
	}

	/**
	 * 登録完了画面　表示処理
	 *
	 * @return "admin/event/regist_complete" 登録完了画面　表示
	 */
	@RequestMapping(path = "/admin/event/regist/complete", method = RequestMethod.GET)
	public String registCompleteFinish() {
		return "admin/event/regist_complete";
	}

	/**
	 * カテゴリIDのリストから、対応するカテゴリ名のリストを取得する
	 *
	 * @param categoryIds カテゴリIDのリスト
	 * @return カテゴリ名のリスト(存在しないIDは除外)
	 */
	private List<String> resolveCategoryNames(List<Integer> categoryIds) {
		List<String> categoryNames = new ArrayList<>();
		if (categoryIds == null) {
			return categoryNames;
		}
		for (Integer categoryId : categoryIds) {
			Category category = categoryRepository.findById(categoryId).orElse(null);
			if (category != null) {
				categoryNames.add(category.getName());
			}
		}
		return categoryNames;
	}
}
