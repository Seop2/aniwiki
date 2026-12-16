import Link from "next/link";
import type { AnimeItem, MediaType } from "@/types";
import { detailPath } from "@/lib/paths";
import DetailContent from "./DetailContent";
import s from "./Detail.module.css";

export default function DetailPage({
  type,
  id,
  similar,
}: {
  type: MediaType;
  id: number;
  similar: AnimeItem[];
}) {
  return (
    <>
      <Link className={s.back} href="/">
        ← 랭킹 보기
      </Link>
      <article className={`${s.page} corners`}>
        <div className="detail-inner">
          <DetailContent type={type} id={id} asPage />
          {similar.length > 0 && (
            <section className="detail-section">
              <h3>비슷한 작품</h3>
              <ul className={s.similar}>
                {similar.map((item) => (
                  <li key={item.id}>
                    <a href={detailPath(type, item.id)}>{item.title}</a>
                    <span>{item.year}</span>
                  </li>
                ))}
              </ul>
            </section>
          )}
        </div>
      </article>
    </>
  );
}
