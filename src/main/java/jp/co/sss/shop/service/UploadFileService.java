package jp.co.sss.shop.service;

import java.io.IOException;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

/**
 * 画像・音声ファイルのアップロード/取得を行うサービスのインタフェース
 * ローカル環境では{@link LocalUploadFileService}、AWS環境では{@link S3UploadFileService}が
 * 有効化されたプロファイルに応じて自動的に選択される。
 *
 * @author System Shared
 */
public interface UploadFileService {

	/**
	 * ファイルのアップロードを行う処理
	 * @param upfile アップロード対象のファイル
	 * @return 正常にアップロードできた場合:ファイル名 失敗もしくはサイズ0バイトの場合:null
	 */
	String saveUploadFile(MultipartFile upfile);

	/**
	 * アップロード済みのファイルを取得する処理
	 * @param fileName 取得対象のファイル名
	 * @return 対象ファイルが存在する場合:Resource 存在しない場合:null
	 * @throws IOException ファイルの取得に失敗した場合
	 */
	Resource loadAsResource(String fileName) throws IOException;

	/**
	 * ファイルの再生/表示用URLを取得する処理
	 * ローカル環境ではアプリ経由の相対パス、AWS環境では有効期限付きの署名付きURLを返す
	 * @param fileName 対象のファイル名
	 * @return fileNameがnullの場合:null それ以外:再生/表示用URL
	 */
	String getPlaybackUrl(String fileName);

}
