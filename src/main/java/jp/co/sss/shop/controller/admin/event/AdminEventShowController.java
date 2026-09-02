package jp.co.sss.shop.controller.admin.event;

import java.util.List;

import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import jp.co.sss.shop.bean.EventBean;
import jp.co.sss.shop.entity.Event;
import jp.co.sss.shop.repository.EventRepository;
import jp.co.sss.shop.service.BeanTools;
import jp.co.sss.shop.util.Constant;

/**
 * イベント管理 一覧・詳細表示機能(運用管理者用)のコントローラクラス
 *
 * @author NOT_NULL
 */
@Controller
public class AdminEventShowController {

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
	 * 一覧データ取得、一覧表示　処理
	 *
	 * @param model Viewとの値受渡し
	 * @param pageable ページ制御用
	 * @return "admin/event/list" 一覧画面 表示
	 */
	@RequestMapping(path = "/admin/event/list", method = { RequestMethod.GET, RequestMethod.POST })
	public String showEventList(Model model, Pageable pageable) {

		// イベント情報を全件検索(開催開始日の新しい順、ページング付き)
		Page<Event> eventsPage = eventRepository.findByDeleteFlagOrderByStartDateDescPage(
				Constant.NOT_DELETED, pageable);

		// エンティティのリストをBeanのリストに変換
		List<EventBean> eventBeanList = beanTools.copyEntityListToEventBeanList(eventsPage.getContent());

		// イベント情報をViewへ渡す
		model.addAttribute("pages", eventsPage);
		model.addAttribute("events", eventBeanList);
		model.addAttribute("url", "/admin/event/list");

		// イベント登録・変更・削除用のセッションスコープを初期化
		session.removeAttribute("eventForm");

		return "admin/event/list";
	}

	/**
	 * イベント情報詳細表示処理
	 *
	 * @param id イベントID
	 * @param model Viewとの値受渡し
	 * @return "admin/event/detail" 詳細画面 表示
	 */
	@RequestMapping(path = "/admin/event/detail/{id}", method = { RequestMethod.GET, RequestMethod.POST })
	public String showEvent(@PathVariable Integer id, Model model) {

		// 対象のイベント情報を取得
		Event event = eventRepository.findByIdAndDeleteFlag(id, Constant.NOT_DELETED);

		if (event == null) {
			// 対象が無い場合、エラー
			return "redirect:/syserror";
		}

		// EventエンティティをEventBeanに変換
		EventBean eventBean = beanTools.copyEntityToEventBean(event);

		// イベント情報をViewへ渡す
		model.addAttribute("event", eventBean);

		// イベント登録・変更・削除用のセッションスコープを初期化
		session.removeAttribute("eventForm");

		return "admin/event/detail";
	}
}
