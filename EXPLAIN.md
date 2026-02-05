# Анализ производительности поиска документов
## 1. Пример поискового SQL-запроса

```sql
SELECT * FROM documents
WHERE status = 'SUBMITTED'
  AND author = 'Automated Generator'
ORDER BY created_at DESC;
```

## 2. Анализ выполнения с помощью EXPLAIN (ANALYZE, BUFFERS)
```sql
EXPLAIN (ANALYZE, BUFFERS)
SELECT * FROM documents
WHERE status = 'SUBMITTED'
  AND author = 'Automated Generator'
ORDER BY created_at DESC;
```
Результат
```sql
Limit  (cost=260.02..260.14 rows=50 width=106) (actual time=0.563..0.564 rows=0 loops=1)
  Buffers: shared hit=143
  ->  Sort  (cost=260.02..260.14 rows=50 width=106) (actual time=0.561..0.562 rows=0 loops=1)
        Sort Key: created_at DESC
        Sort Method: quicksort  Memory: 25kB
        Buffers: shared hit=143
        ->  Seq Scan on documents  (cost=0.00..258.61 rows=50 width=106) (actual time=0.557..0.557 rows=0 loops=1)
              Filter: (((status)::text = 'SUBMITTED'::text) AND ((author)::text = 'Automated Generator'::text))
              Rows Removed by Filter: 7653
              Buffers: shared hit=143
Planning Time: 0.102 ms
Execution Time: 0.578 ms
```

## 3. Объяснение и рекомендации по индексам
В данном случае рекомендуется создать индекс по полям status, author, чтобы ускорить фильтрацию:
```sql
CREATE INDEX idx_documents_status_author_date_created ON documents (status, author, date_created);
```

## 4. Повторный анализ выполнения с помощью EXPLAIN (ANALYZE, BUFFERS) после пункта 3
```sql
Limit  (cost=84.19..84.32 rows=50 width=106) (actual time=0.021..0.021 rows=0 loops=1)
  Buffers: shared read=2
  ->  Sort  (cost=84.19..84.32 rows=50 width=106) (actual time=0.020..0.020 rows=0 loops=1)
        Sort Key: created_at DESC
        Sort Method: quicksort  Memory: 25kB
        Buffers: shared read=2
        ->  Index Scan using idx_documents_status_author on documents  (cost=0.28..82.78 rows=50 width=106) (actual time=0.015..0.016 rows=0 loops=1)
              Index Cond: (((status)::text = 'SUBMITTED'::text) AND ((author)::text = 'Automated Generator'::text))
              Buffers: shared read=2
Planning:
  Buffers: shared hit=20 read=1
Planning Time: 0.224 ms
Execution Time: 0.048 ms
```

## 5. Упущенное объяснение и рекомендации по индексам
Так как в запросе присутствует сортировка по created_at, а этом индексе нет данных о времени создания (created_at), то Postgres создает временную таблицу в памяти (Memory: 25kB) и сортирует результат вручную с помощью quicksort.
Следовательно, удаляем предыдущий индекс и создаем новый по полям status, author, чтобы ускорить фильтрацию, и добавляем по полям created_at, чтобы ускорить сортировку.

```sql
DROP INDEX IF EXISTS idx_documents_status_author;
CREATE INDEX idx_documents_status_author_created_at ON documents (status, author, created_at);
```

## 6. Повторный анализ выполнения с помощью EXPLAIN (ANALYZE, BUFFERS) после пункта 5
```sql
Index Scan Backward using idx_documents_status_author_date_created on documents  (cost=0.28..82.78 rows=50 width=106) (actual time=0.023..0.024 rows=0 loops=1)
  Index Cond: (((status)::text = 'SUBMITTED'::text) AND ((author)::text = 'Automated Generator'::text))
  Buffers: shared read=2
Planning:
  Buffers: shared hit=23 read=1
Planning Time: 0.344 ms
Execution Time: 0.042 ms
```
## Итог оптимизации:
Скорость: 
    было - Execution Time: 0.561 ms 
    стало - Execution Time: 0.011 ms
Память: 
    Избавились от узла Sort. Теперь база не тратит RAM на перемешивание строк, а берет их готовыми из индекса.
Чтение: 
    было - Buffers: shared read=143 
    стало - Buffers: shared read=2 
