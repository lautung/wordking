class PageResponse<T> {
  final List<T> content;
  final int page;
  final int size;
  final int totalElements;
  final int totalPages;

  PageResponse({required this.content, required this.page, required this.size, required this.totalElements, required this.totalPages});

  factory PageResponse.fromJson(Map<String, dynamic> json, T Function(dynamic) fromJsonT) => PageResponse(
    content: (json['content'] as List).map(fromJsonT).toList(),
    page: json['page'], size: json['size'],
    totalElements: json['totalElements'], totalPages: json['totalPages'],
  );
}
