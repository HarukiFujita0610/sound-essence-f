package jp.co.sss.shop.controller.admin.event;

import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import jp.co.sss.shop.entity.Event;
import jp.co.sss.shop.form.EventForm;
import jp.co.sss.shop.repository.EventRepository;
import jp.co.sss.shop.service.BeanTools;
import jp.co.sss.shop.util.Constant;

/**
 * イベント管理 削除機能のコントローラクラス
 *
 * @author NOT_NULL
 */
@Controller
public class AdminEventDeleteController {

	/**
	 * イベント情報　リポジトリ
	 */
	@Autowired
	EventRepository eventRepository;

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
	 * 確認画面　表示処理(POST)
	 *
	 * @param id 削除対象ID
	 * @return "redirect:/admin/event/delete/check" 削除確認画面　表示
	 */
	@RequestMapping(path = "/admin/event/delete/check/{id}", method = RequestMethod.POST)
	public String deleteCheck(@PathVariable Integer id) {

		// 対象のイベント情報を取得
		Event event = eventRepository.findByIdAndDeleteFlag(id, Constant.NOT_DELETED);

		if (event == null) {
			// 対象が無い場合、エラー
			return "redirect:/syserror";
		}

		// 取得情報から表示フォーム情報を生成
		EventForm eventForm = beanTools.copyEntityToEventForm(event);

		// セッションに取得情報を保持
		session.setAttribute("eventForm", eventForm);

		return "redirect:/admin/event/delete/check";
	}

	/**
	 * 削除確認画面　表示処理(GET)
	 *
	 * @param model Viewとの値受渡し
	 * @return "admin/event/delete_check" 削除確認画面 表示
	 */
	@RequestMapping(path = "/admin/event/delete/check", method = RequestMethod.GET)
	public String deleteCheckView(Model model) {

		// セッションから入力フォーム表示情報取得
		EventForm eventForm = (EventForm) session.getAttribute("eventForm");
		if (eventForm == null) {
			// セッション情報がない場合、エラー
			return "redirect:/syserror";
		}

		model.addAttribute("eventForm", eventForm);

		return "admin/event/delete_check";
	}

	/**
	 * 削除処理、完了画面表示処理
	 *
	 * @return "redirect:/admin/event/delete/complete" 削除完了画面　表示
	 */
	@RequestMapping(path = "/admin/event/delete/complete", method = RequestMethod.POST)
	public String deleteComplete() {

		// セッションから削除対象フォーム情報を取得
		EventForm eventForm = (EventForm) session.getAttribute("eventForm");
		if (eventForm == null) {
			// セッション情報がない場合、エラー
			return "redirect:/syserror";
		}

		// イベント情報を取得
		Event event = eventRepository.findByIdAndDeleteFlag(eventForm.getId(), Constant.NOT_DELETED);

		if (event == null) {
			// 対象が無い場合、エラー
			return "redirect:/syserror";
		}

		// 削除フラグを立てる(論理削除)
		event.setDeleteFlag(Constant.DELETED);

		// イベント情報を保存
		eventRepository.save(event);

		// セッションの削除対象情報を削除
		session.removeAttribute("eventForm");

		// 削除完了画面　表示処理(二重送信対策のためリダイレクト)
		return "redirect:/admin/event/delete/complete";
	}

	/**
	 * 削除完了画面表示
	 *
	 * @return "admin/event/delete_complete" 削除完了画面
	 */
	@RequestMapping(path = "/admin/event/delete/complete", method = RequestMethod.GET)
	public String deleteCompleteFinish() {
		return "admin/event/delete_complete";
	}
}
