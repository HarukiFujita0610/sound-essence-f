package jp.co.sss.shop.controller.admin.event;

import java.util.ArrayList;
import java.util.List;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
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
import jp.co.sss.shop.util.Constant;

/**
 * イベント管理 変更機能のコントローラクラス
 *
 * @author NOT_NULL
 */
@Controller
public class AdminEventUpdateController {

	/**
	 * イベント情報　リポジトリ
	 */
	@Autowired
	EventRepository eventRepository;

	/**
	 * カテゴリ情報　リポジトリ
	 */
	@Autowired
	CategoryRepository categoryRepository;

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
	 * 変更入力画面　初期表示処理(POST)
	 *
	 * @param id 変更対象ID
	 * @return "redirect:/admin/event/update/input" 変更入力画面　表示処理
	 */
	@RequestMapping(path = "/admin/event/update/input/{id}", method = RequestMethod.POST)
	public String updateInputInit(@PathVariable Integer id) {

		// セッションスコープより入力情報を取り出す
		EventForm eventForm = (EventForm) session.getAttribute("eventForm");

		if (eventForm == null) {
			// セッション情報がない場合、詳細画面からの遷移と判断し初期値を準備

			// 変更対象の情報を取得
			Event event = eventRepository.findByIdAndDeleteFlag(id, Constant.NOT_DELETED);

			if (event == null) {
				// 対象が無い場合、エラー
				return "redirect:/syserror";
			}

			// 初期表示用フォーム情報の生成
			eventForm = beanTools.copyEntityToEventForm(event);
			// 変更入力フォームをセッションに保持
			session.setAttribute("eventForm", eventForm);
		}

		return "redirect:/admin/event/update/input";
	}

	/**
	 * 変更入力画面　表示処理(GET)
	 *
	 * @param model Viewとの値受渡し
	 * @return "admin/event/update_input" 変更入力画面 表示
	 */
	@RequestMapping(path = "/admin/event/update/input", method = RequestMethod.GET)
	public String updateInput(Model model) {

		// セッションから入力フォーム表示情報取得
		EventForm eventForm = (EventForm) session.getAttribute("eventForm");
		if (eventForm == null) {
			// セッション情報がない場合、エラー
			return "redirect:/syserror";
		}

		BindingResult result = (BindingResult) session.getAttribute("result");
		if (result != null) {
			// セッションにエラー情報がある場合、エラー情報をリクエストスコープに設定
			model.addAttribute("org.springframework.validation.BindingResult.eventForm", result);
			// セッションのエラー情報を削除
			session.removeAttribute("result");
		}

		model.addAttribute("eventForm", eventForm);

		return "admin/event/update_input";
	}

	/**
	 * 変更入力確認処理
	 *
	 * @param form 入力フォーム
	 * @param result 入力チェック結果
	 * @return
	 *   入力値エラーあり："redirect:/admin/event/update/input" 変更入力画面　表示処理
	 *   入力値エラーなし："redirect:/admin/event/update/check" 変更確認画面　表示処理
	 */
	@RequestMapping(path = "/admin/event/update/check", method = RequestMethod.POST)
	public String updateInputCheck(@Valid @ModelAttribute EventForm form, BindingResult result) {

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

		// 選択したカテゴリの名前をFormクラスにセット
		if (form.getCategoryIds() != null && !form.getCategoryIds().isEmpty()) {
			List<String> categoryNames = new ArrayList<>();
			for (Integer categoryId : form.getCategoryIds()) {
				Category category = categoryRepository.findById(categoryId).orElse(null);
				if (category != null) {
					categoryNames.add(category.getName());
				}
			}
			form.setCategoryNames(categoryNames);
		}

		// 入力された情報をセッションに保持
		session.setAttribute("eventForm", form);

		if (result.hasErrors()) {
			// 入力値にエラーがあった場合、エラー情報をセッションに保持し、変更入力画面を表示
			session.setAttribute("result", result);
			return "redirect:/admin/event/update/input";
		}

		return "redirect:/admin/event/update/check";
	}

	/**
	 * 変更確認画面　表示処理
	 *
	 * @param model Viewとの値受渡し
	 * @return "admin/event/update_check" 確認画面表示
	 */
	@RequestMapping(path = "/admin/event/update/check", method = RequestMethod.GET)
	public String updateCheck(Model model) {

		// セッションから情報取得
		EventForm eventForm = (EventForm) session.getAttribute("eventForm");
		if (eventForm == null) {
			// セッション情報が無い場合、エラー
			return "redirect:/syserror";
		}

		model.addAttribute("eventForm", eventForm);

		return "admin/event/update_check";
	}

	/**
	 * 変更登録、完了画面表示処理
	 *
	 * @return "redirect:/admin/event/update/complete" 変更完了画面　表示
	 */
	@Transactional
	@RequestMapping(path = "/admin/event/update/complete", method = RequestMethod.POST)
	public String updateComplete() {

		// セッション保持情報から入力値再取得
		EventForm eventForm = (EventForm) session.getAttribute("eventForm");
		if (eventForm == null) {
			// セッション情報が無い場合、エラー
			return "redirect:/syserror";
		}

		// 変更対象の情報を取得
		Event event = eventRepository.findByIdAndDeleteFlag(eventForm.getId(), Constant.NOT_DELETED);

		if (event == null) {
			// 対象が無い場合、エラー
			return "redirect:/syserror";
		}

		// 入力値以外の情報を一時退避
		String deleteFlag = event.getDeleteFlag();

		// 入力フォーム情報を、取得済みの変更対象エンティティに上書きコピーする
		BeanUtils.copyProperties(eventForm, event, "eventCategories");

		// 入力値以外の情報をエンティティに設定
		event.setDeleteFlag(deleteFlag);

		// イベント情報を保存
		eventRepository.save(event);

		// イベントとカテゴリの紐づけを、入力された内容で作り直す
		List<EventCategory> currentEventCategories = eventCategoryRepository.findByEvent(event);
		eventCategoryRepository.deleteAll(currentEventCategories);

		List<Integer> categoryIds = eventForm.getCategoryIds();
		if (categoryIds != null) {
			for (Integer categoryId : categoryIds) {
				Category category = categoryRepository.findById(categoryId).orElse(null);
				if (category != null) {
					EventCategory eventCategory = new EventCategory();
					eventCategory.setEvent(event);
					eventCategory.setCategory(category);
					eventCategoryRepository.save(eventCategory);
				}
			}
		}

		// セッション情報の削除
		session.removeAttribute("eventForm");

		// 変更完了画面　表示処理(二重送信対策のためリダイレクト)
		return "redirect:/admin/event/update/complete";
	}

	/**
	 * 変更完了画面　表示
	 *
	 * @return "admin/event/update_complete"
	 */
	@RequestMapping(path = "/admin/event/update/complete", method = RequestMethod.GET)
	public String updateCompleteFinish() {
		return "admin/event/update_complete";
	}
}
